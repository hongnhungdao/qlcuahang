package controller;

import dao.ProviderDAO;
import dao.ImportDAO;
import dao.ProductDAO;
import model.Provider;
import model.Product;
import model.ImportDetail;
import model.Import;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.io.PrintWriter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.sql.Timestamp;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ProviderServlet")
public class ProviderServlet extends HttpServlet {
    private final ProviderDAO providerDAO = new ProviderDAO();
    private final ImportDAO importDAO = new ImportDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "prepareImport":
            case "importStock":
                request.setAttribute("providers", providerDAO.getAllProviders(""));
                request.setAttribute("products", productDAO.getAllProducts()); 
                request.getRequestDispatcher("/import/import-stock.jsp").forward(request, response);
                break;

            case "history":
            case "listImport":
                listImport(request, response);
                break;

            case "viewDetail":
                String id = request.getParameter("id");
                Import importMaster = importDAO.getImportById(id);
                List<ImportDetail> details = importDAO.getDetailsByImportId(id);
                request.setAttribute("importMaster", importMaster);
                request.setAttribute("importDetails", details);
                request.getRequestDispatcher("/import/view-import-detail.jsp").forward(request, response);
                break;

            case "delete":
                providerDAO.delete(request.getParameter("id"));
                response.sendRedirect("ProviderServlet?action=list");
                break;
            
            case "printImportHTML": 
            printImportHTML(request, response);
            break;
            
            case "exportImportPDF":
                exportImportPDF(request, response);
                return;    

            case "list":
            default:
                String search = request.getParameter("search");
                request.setAttribute("providers", providerDAO.getAllProviders(search));
                request.getRequestDispatcher("/import/provider-management.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        if ("saveImport".equals(action)) {
            handleSaveImport(request, response);
        } else if ("add".equals(action)) {
            String id = request.getParameter("id");
            String name = request.getParameter("name");
            String address = request.getParameter("address");
            String phone = request.getParameter("phone");
            String email = request.getParameter("email");

            Provider p = new Provider(id, name, address, phone, email);
            providerDAO.insert(p); 
            response.sendRedirect("ProviderServlet?action=list");

        } else if ("update".equals(action)) {
            Provider p = new Provider(
                request.getParameter("id"), request.getParameter("name"),
                request.getParameter("address"), request.getParameter("phone"),
                request.getParameter("email")
            );
            providerDAO.update(p);
            response.sendRedirect("ProviderServlet?action=list");
        }
    }

    private void handleSaveImport(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String importId = request.getParameter("id");
            if (importId == null || importId.trim().isEmpty()) {
                importId = request.getParameter("importId");
            }

            String providerId = request.getParameter("providerId"); 

            // 1. FIX LỖI MÃ NHÀ CUNG CẤP: Tự động tách lấy chữ trong ngoặc đơn 
            if (providerId != null && providerId.contains("(")) {
                providerId = providerId.substring(providerId.indexOf("(") + 1, providerId.indexOf(")")).trim();
            }
            System.out.println("==== MÃ NCC CHUẨN BỊ LƯU XUỐNG DB LÀ: [" + providerId + "] ====");
            String jsonData = request.getParameter("importListData");

            if (jsonData != null && !jsonData.isEmpty()) {
                // 2. FIX LỖI NGÀY THÁNG RỖNG: Dùng thư viện Gson tự động bỏ qua nếu ngày bị trống
                Gson gson = new GsonBuilder()
                        .setDateFormat("yyyy-MM-dd")
                        .create();

                List<ImportDetail> details = gson.fromJson(jsonData, new TypeToken<ArrayList<ImportDetail>>(){}.getType());

                BigDecimal totalAmount = BigDecimal.ZERO;
                for (ImportDetail d : details) {
                    // --- BẮT ĐẦU: LOGIC LÀM TRÒN GIÁ BÁN LÊN HÀNG NGHÌN ---
                    if (d.getSalePrice() != null && d.getSalePrice().compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal roundedSalePrice = d.getSalePrice()
                                .divide(new BigDecimal("1000"))
                                .setScale(0, java.math.RoundingMode.CEILING)
                                .multiply(new BigDecimal("1000"));
                        d.setSalePrice(roundedSalePrice); // Gán lại giá đã làm tròn (VD: 44735 -> 45000)
                    }
                    // --- KẾT THÚC: LOGIC LÀM TRÒN ---

                    if (d.getTotalPrice() != null) {
                        totalAmount = totalAmount.add(d.getTotalPrice());
                    }
                }

                // Gọi hàm lưu xuống DB
                boolean success = importDAO.saveImport(importId, providerId, totalAmount, details);

                if (success) {
                    response.sendRedirect("ProviderServlet?action=listImport"); // Thành công chuyển trang
                } else {
                    // Thất bại do DB
                    response.sendRedirect("ProviderServlet?action=prepareImport&error=LoiDatabase_XemConsole");
                }
            }
        } catch (Exception e) {
            // In lỗi ra màn hình đen Console để dễ tìm nguyên nhân
            System.err.println("==== LỖI TẠI SERVLET ====");
            e.printStackTrace(); 
            response.sendRedirect("ProviderServlet?action=prepareImport&error=LoiDuLieu_XemConsole");
        }
    }

        private void listImport(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
            String fromDate = request.getParameter("fromDate");
            String toDate = request.getParameter("toDate");
            List<Import> list;

                if (fromDate != null && !fromDate.trim().isEmpty() && toDate != null && !toDate.trim().isEmpty()) {            
                    list = importDAO.getImportsByDate(fromDate, toDate);
                System.out.println("DEBUG: Dang loc tu " + fromDate + " den " + toDate);
                    list = importDAO.getImportsByDate(fromDate, toDate);
                } else {
                    System.out.println("DEBUG: Lay toan bo lich su nhap");
                    list = importDAO.getAllImports();
                }

            request.setAttribute("importHistory", list);
            request.getRequestDispatcher("/import/list-import-stock.jsp").forward(request, response);
        }


        private void exportImportPDF(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String importId = request.getParameter("id");
        Import imp = importDAO.getImportById(importId);
        List<ImportDetail> details = importDAO.getDetailsByImportId(importId);

        if (imp == null) return;

        // --- THIẾT LẬP RESPONSE ---
        response.reset();
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=PhieuNhap_" + importId + ".pdf");

        // Khổ A4, lề 36pt (~1.27cm)
        com.itextpdf.text.Document document = new com.itextpdf.text.Document(com.itextpdf.text.PageSize.A4, 36, 36, 36, 36);

        try (java.io.OutputStream out = response.getOutputStream()) {
            com.itextpdf.text.pdf.PdfWriter writer = com.itextpdf.text.pdf.PdfWriter.getInstance(document, out);
            document.open();

            // --- THIẾT LẬP FONT ---
            String fontPath = getServletContext().getRealPath("/fonts/tahoma.ttf");
            String fontBoldPath = getServletContext().getRealPath("/fonts/tahomabd.ttf");
            com.itextpdf.text.pdf.BaseFont bf;
            com.itextpdf.text.pdf.BaseFont bfBold;
            try {
                bf = com.itextpdf.text.pdf.BaseFont.createFont(fontPath, com.itextpdf.text.pdf.BaseFont.IDENTITY_H, com.itextpdf.text.pdf.BaseFont.EMBEDDED);
                bfBold = com.itextpdf.text.pdf.BaseFont.createFont(fontBoldPath, com.itextpdf.text.pdf.BaseFont.IDENTITY_H, com.itextpdf.text.pdf.BaseFont.EMBEDDED);
            } catch (Exception e) {
                bf = com.itextpdf.text.pdf.BaseFont.createFont("C:\\Windows\\Fonts\\tahoma.ttf", com.itextpdf.text.pdf.BaseFont.IDENTITY_H, com.itextpdf.text.pdf.BaseFont.EMBEDDED);
                bfBold = com.itextpdf.text.pdf.BaseFont.createFont("C:\\Windows\\Fonts\\tahomabd.ttf", com.itextpdf.text.pdf.BaseFont.IDENTITY_H, com.itextpdf.text.pdf.BaseFont.EMBEDDED);
            }

            com.itextpdf.text.Font fontTitle = new com.itextpdf.text.Font(bfBold, 16, com.itextpdf.text.Font.NORMAL);
            com.itextpdf.text.Font fontHeader = new com.itextpdf.text.Font(bfBold, 11, com.itextpdf.text.Font.NORMAL);
            com.itextpdf.text.Font fontBold = new com.itextpdf.text.Font(bfBold, 10, com.itextpdf.text.Font.NORMAL);
            com.itextpdf.text.Font fontNormal = new com.itextpdf.text.Font(bf, 10, com.itextpdf.text.Font.NORMAL);
            com.itextpdf.text.Font fontItalic = new com.itextpdf.text.Font(bf, 9, com.itextpdf.text.Font.ITALIC);

            // --- 1. THÔNG TIN NHÀ THUỐC ---
            com.itextpdf.text.Paragraph pName = new com.itextpdf.text.Paragraph("NHÀ THUỐC VƯƠNG HƯƠNG", fontHeader);
            pName.setAlignment(com.itextpdf.text.Element.ALIGN_LEFT);
            document.add(pName);

            com.itextpdf.text.Paragraph pAddr = new com.itextpdf.text.Paragraph("ĐC: 162A Tổ 12, Hà Trung, Hà Lầm, Quảng Ninh\nSĐT: 0976.535.189", fontNormal);
            pAddr.setAlignment(com.itextpdf.text.Element.ALIGN_LEFT);
            pAddr.setLeading(12);
            document.add(pAddr);

            // --- 2. TIÊU ĐỀ PHIẾU ---
            com.itextpdf.text.Paragraph pTitle = new com.itextpdf.text.Paragraph("\nPHIẾU NHẬP KHO HÀNG HÓA", fontTitle);
            pTitle.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            pTitle.setSpacingAfter(20);
            document.add(pTitle);

            // --- 3. THÔNG TIN CHUNG (Dùng 3 cột để đẩy NCC sang phải) ---
            com.itextpdf.text.pdf.PdfPTable infoTable = new com.itextpdf.text.pdf.PdfPTable(3);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1.5f, 0.5f, 2f}); 

            // Cột 1: Thông tin phiếu
            com.itextpdf.text.pdf.PdfPCell cellLeft = new com.itextpdf.text.pdf.PdfPCell();
            cellLeft.setBorder(0);
            cellLeft.addElement(new com.itextpdf.text.Paragraph("Mã phiếu: ", fontBold));
            cellLeft.addElement(new com.itextpdf.text.Paragraph(imp.getId(), fontBold));
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
            cellLeft.addElement(new com.itextpdf.text.Paragraph("Ngày nhập: " + (imp.getImportDate() != null ? sdf.format(imp.getImportDate()) : "N/A"), fontNormal));
            infoTable.addCell(cellLeft);

            // Cột 2: Cột trống 
            com.itextpdf.text.pdf.PdfPCell cellEmpty = new com.itextpdf.text.pdf.PdfPCell();
            cellEmpty.setBorder(0);
            infoTable.addCell(cellEmpty);

            // Cột 3: Thông tin Nhà cung cấp 
            com.itextpdf.text.pdf.PdfPCell cellRight = new com.itextpdf.text.pdf.PdfPCell();
            cellRight.setBorder(0);
            cellRight.addElement(new com.itextpdf.text.Paragraph("Nhà cung cấp: " + (imp.getSupplierName() != null ? imp.getSupplierName() : "N/A"), fontBold));
            cellRight.addElement(new com.itextpdf.text.Paragraph("Địa chỉ: " + (imp.getSupplierAddress() != null ? imp.getSupplierAddress() : "Chưa cập nhật"), fontNormal));
            cellRight.addElement(new com.itextpdf.text.Paragraph("SĐT: " + (imp.getSupplierPhone() != null ? imp.getSupplierPhone() : "") + " | Email: " + (imp.getSupplierEmail() != null ? imp.getSupplierEmail() : ""), fontNormal));
            infoTable.addCell(cellRight);

            document.add(infoTable);

            // --- ĐƯỜNG KẺ NÉT ĐỨT ---
            document.add(new com.itextpdf.text.Paragraph(" ", fontNormal));
            com.itextpdf.text.pdf.draw.DottedLineSeparator dottedline = new com.itextpdf.text.pdf.draw.DottedLineSeparator();
            dottedline.setLineWidth(1f);
            dottedline.setGap(2f);
            document.add(new com.itextpdf.text.Chunk(dottedline));
            document.add(new com.itextpdf.text.Paragraph(" ", fontNormal));

            // --- 4. BẢNG CHI TIẾT SẢN PHẨM ---
            com.itextpdf.text.pdf.PdfPTable table = new com.itextpdf.text.pdf.PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4f, 2f, 1.2f, 2f, 2f});

            String[] headers = {"Tên thuốc", "Mã lô", "Số lượng", "Giá nhập", "Thành tiền"};
            for (String h : headers) {
                com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(h, fontBold));
                cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                cell.setBackgroundColor(com.itextpdf.text.BaseColor.LIGHT_GRAY);
                cell.setPadding(8);
                table.addCell(cell);
            }

            if (details != null) {
                for (ImportDetail d : details) {
                    table.addCell(createCell(d.getProductName(), fontNormal, "left"));
                    table.addCell(createCell(d.getBatchId(), fontNormal, "center"));
                    table.addCell(createCell(String.valueOf(d.getQuantity()), fontNormal, "center"));
                    table.addCell(createCell(String.format("%,.0f", d.getImportPrice()), fontNormal, "right"));
                    table.addCell(createCell(String.format("%,.0f", d.getTotalPrice()), fontNormal, "right"));
                }
            }
            document.add(table);

            // --- 5. TỔNG TIỀN ---
            double grandTotal = (imp.getTotalAmount() != null) ? imp.getTotalAmount().doubleValue() : 0;
            com.itextpdf.text.Paragraph total = new com.itextpdf.text.Paragraph("\nTỔNG CỘNG THANH TOÁN: " + String.format("%,.0f", grandTotal) + " VND", fontBold);
            total.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            total.setSpacingAfter(60); 
            document.add(total);

            // --- 6. PHẦN CHỮ KÝ ---
            com.itextpdf.text.pdf.PdfPTable signTable = new com.itextpdf.text.pdf.PdfPTable(3);
            signTable.setWidthPercentage(100);

            String[][] signConfigs = {
                {"Người lập phiếu", "(Ký, họ tên)"},
                {"Người nhận hàng", "(Ký, họ tên)"},
                {"Đại diện nhà cung cấp", "(Ký, họ tên, đóng dấu)"}
            };

            for (String[] config : signConfigs) {
                com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell();
                cell.setBorder(0);
                com.itextpdf.text.Paragraph pT = new com.itextpdf.text.Paragraph(config[0], fontBold);
                pT.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                cell.addElement(pT);
                com.itextpdf.text.Paragraph pS = new com.itextpdf.text.Paragraph(config[1], fontItalic);
                pS.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                cell.addElement(pS);
                signTable.addCell(cell);
            }
            document.add(signTable);

            document.close();
            out.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Hàm hỗ trợ tạo Cell (Nhớ giữ lại hoặc cập nhật hàm này)
    private com.itextpdf.text.pdf.PdfPCell createCell(String text, com.itextpdf.text.Font font, String align) {
        com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(text != null ? text : "", font));
        cell.setBorder(1);
        cell.setPadding(6);
        cell.setVerticalAlignment(com.itextpdf.text.Element.ALIGN_MIDDLE);
        if ("center".equalsIgnoreCase(align)) {
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        } else if ("right".equalsIgnoreCase(align)) {
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
        } else {
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_LEFT);
        }
        return cell;
    }

    private void printImportHTML(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String importId = request.getParameter("id");
        Import imp = importDAO.getImportById(importId);
        List<ImportDetail> details = importDAO.getDetailsByImportId(importId);

        if (imp == null) return;

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter(); // Hết báo đỏ sau khi thêm import java.io.PrintWriter;

        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>In phiếu nhập " + importId + "</title>");
        out.println("<style>");
        out.println("  body { font-family: 'Tahoma', sans-serif; font-size: 13px; line-height: 1.5; padding: 20px; color: #000; }");
        out.println("  @media print { @page { size: A4; margin: 1cm; } .no-print { display: none; } }");

        // Header nhà thuốc
        out.println("  .nhathuoc-info { text-align: left; margin-bottom: 20px; }");
        out.println("  .nhathuoc-name { font-weight: bold; font-size: 15px; text-transform: uppercase; }");

        // Tiêu đề phiếu
        out.println("  .title { text-align: center; font-weight: bold; font-size: 22px; margin: 20px 0; }");

        // Khối thông tin chung (Chia 2 bên)
        out.println("  .info-container { display: flex; justify-content: space-between; margin-bottom: 20px; }");
        out.println("  .info-left { width: 45%; }");
        out.println("  .info-right { width: 50%; text-align: left; }"); // Di chuyển sang phải nhưng chữ căn trái

        // Bảng dữ liệu
        out.println("  table { width: 100%; border-collapse: collapse; margin-top: 10px; }");
        out.println("  table, th, td { border: 1px solid black; padding: 8px; }");
        out.println("  th { background-color: #f2f2f2; font-weight: bold; }");
        out.println("  .text-right { text-align: right; }");
        out.println("  .text-center { text-align: center; }");

        // Chữ ký
        out.println("  .sign-section { display: flex; justify-content: space-around; margin-top: 60px; text-align: center; }");
        out.println("  .sign-box { width: 30%; }");
        out.println("</style>");
        out.println("</head><body onload='window.print()'>");

        // 1. Thông tin nhà thuốc
        out.println("<div class='nhathuoc-info'>");
        out.println("  <div class='nhathuoc-name'>NHÀ THUỐC VƯƠNG HƯƠNG</div>");
        out.println("  <div>ĐC: 162A Tổ 12, Hà Trung, Hà Lầm, Quảng Ninh</div>");
        out.println("  <div>SĐT: 0976.535.189</div>");
        out.println("</div>");

        // 2. Tiêu đề
        out.println("<div class='title'>PHIẾU NHẬP KHO HÀNG HÓA</div>");

        // 3. Thông tin chi tiết 
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
        out.println("<div class='info-container'>");
        out.println("  <div class='info-left'>");
        out.println("    <strong>Mã phiếu: " + imp.getId() + "</strong><br>");
        out.println("    Ngày nhập: " + (imp.getImportDate() != null ? sdf.format(imp.getImportDate()) : "N/A"));
        out.println("  </div>");
        out.println("  <div class='info-right'>");
        out.println("    <strong>Nhà cung cấp: " + (imp.getSupplierName() != null ? imp.getSupplierName() : "N/A") + "</strong><br>");
        out.println("    Địa chỉ: " + (imp.getSupplierAddress() != null ? imp.getSupplierAddress() : "Chưa cập nhật") + "<br>");
        out.println("    SĐT: " + (imp.getSupplierPhone() != null ? imp.getSupplierPhone() : "") + " | Email: " + (imp.getSupplierEmail() != null ? imp.getSupplierEmail() : ""));
        out.println("  </div>");
        out.println("</div>");

        // 4. Bảng hàng hóa
        out.println("<table><thead><tr>");
        out.println("  <th>Tên thuốc</th><th>Mã lô</th><th>SL</th><th>Giá nhập</th><th>Thành tiền</th>");
        out.println("</tr></thead><tbody>");
        if (details != null) {
            for (ImportDetail d : details) {
                out.println("<tr>");
                out.println("  <td>" + d.getProductName() + "</td>");
                out.println("  <td class='text-center'>" + d.getBatchId() + "</td>");
                out.println("  <td class='text-center'>" + d.getQuantity() + "</td>");
                out.println("  <td class='text-right'>" + String.format("%,.0f", d.getImportPrice()) + "</td>");
                out.println("  <td class='text-right'>" + String.format("%,.0f", d.getTotalPrice()) + "</td>");
                out.println("</tr>");
            }
        }
        out.println("</tbody></table>");

        // 5. Tổng cộng
        out.println("<p style='text-align: right; font-weight: bold; font-size: 14px; margin-top: 15px;'>");
        out.println("  TỔNG CỘNG THANH TOÁN: " + String.format("%,.0f", imp.getTotalAmount()) + " VND");
        out.println("</p>");

        // 6. Chữ ký 
        out.println("<div class='sign-section'>");
        out.println("  <div class='sign-box'><strong>Người lập phiếu</strong><br><i>(Ký, họ tên)</i></div>");
        out.println("  <div class='sign-box'><strong>Người nhận hàng</strong><br><i>(Ký, họ tên)</i></div>");
        out.println("  <div class='sign-box'><strong>Đại diện nhà cung cấp</strong><br><i>(Ký, họ tên, đóng dấu)</i></div>");
        out.println("</div>");

        out.println("</body></html>");
    }

}

