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
            providerDAO.insert(p); // Gọi hàm insert từ ProviderDAO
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


//    private void handleSaveImport(HttpServletRequest request, HttpServletResponse response) throws IOException {
//        try {
//            // 1. SỬA LỖI TÊN PARAMETER: Lấy theo "id" trước, nếu rỗng thì lấy theo "importId"
//            String importId = request.getParameter("id");
//            if (importId == null || importId.trim().isEmpty()) {
//                importId = request.getParameter("importId");
//            }
//            if (importId != null) importId = importId.trim();
//            
//            String providerId = request.getParameter("providerId"); 
//            String jsonData = request.getParameter("importListData");
//
//
//            if (jsonData != null && !jsonData.isEmpty()) {
//                Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd").create();
//                Type listType = new TypeToken<ArrayList<ImportDetail>>(){}.getType();
//                List<ImportDetail> details = gson.fromJson(jsonData, listType);
//
//                BigDecimal totalAmount = BigDecimal.ZERO; 
//                for (ImportDetail d : details) {
//                    if (d.getTotalPrice() != null) {
//                        totalAmount = totalAmount.add(d.getTotalPrice());
//                    }
//                }
//
//                // Thực hiện lưu vào DB
//                boolean success = importDAO.saveImport(importId, providerId, totalAmount, details);
//                
//                System.out.println("Kết quả lưu xuống DB: " + success);
//                
//                if (success) {
//                    response.sendRedirect("ProviderServlet?action=history");
//                } else {
//                    response.sendRedirect("ProviderServlet?action=prepareImport&error=failed");
//                }
//            } else {
//                System.out.println("LỖI: Chuỗi JSON gửi về bị rỗng!");
//                response.sendRedirect("ProviderServlet?action=prepareImport&error=empty_data");
//            }
//        } catch (Exception e) {
//            System.out.println("LỖI TRONG QUÁ TRÌNH XỬ LÝ (Exception): " + e.getMessage());
//            e.printStackTrace();
//            response.sendRedirect("ProviderServlet?action=prepareImport&error=" + e.getMessage());
//        }
//    }
    // Sửa đoạn gọi hàm lưu trong handleSaveImport của ProviderServlet.java

private void handleSaveImport(HttpServletRequest request, HttpServletResponse response) throws IOException {
    try {
        String importId = request.getParameter("id");
        if (importId == null || importId.trim().isEmpty()) {
            importId = request.getParameter("importId");
        }
        
        String providerId = request.getParameter("providerId"); 
        
        // 1. FIX LỖI MÃ NHÀ CUNG CẤP: Tự động tách lấy chữ trong ngoặc đơn (ví dụ: SAN)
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
                if (d.getTotalPrice() != null) totalAmount = totalAmount.add(d.getTotalPrice());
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

        // Khổ A4
        com.itextpdf.text.Document document = new com.itextpdf.text.Document(com.itextpdf.text.PageSize.A4, 36, 36, 36, 36);

        try (java.io.OutputStream out = response.getOutputStream()) {
            com.itextpdf.text.pdf.PdfWriter writer = com.itextpdf.text.pdf.PdfWriter.getInstance(document, out);
            document.open();

            // --- GIẢI PHÁP SỬA LỖI FONT TRIỆT ĐỂ (Theo mẫu Hóa đơn của bạn) ---
            String fontPath = getServletContext().getRealPath("/fonts/tahoma.ttf");
            String fontBoldPath = getServletContext().getRealPath("/fonts/tahomabd.ttf");

            com.itextpdf.text.pdf.BaseFont bf;
            com.itextpdf.text.pdf.BaseFont bfBold;
            try {
                // Ép dùng IDENTITY_H (Hỗ trợ Unicode) và EMBEDDED = true
                bf = com.itextpdf.text.pdf.BaseFont.createFont(fontPath, com.itextpdf.text.pdf.BaseFont.IDENTITY_H, com.itextpdf.text.pdf.BaseFont.EMBEDDED);
                bfBold = com.itextpdf.text.pdf.BaseFont.createFont(fontBoldPath, com.itextpdf.text.pdf.BaseFont.IDENTITY_H, com.itextpdf.text.pdf.BaseFont.EMBEDDED);
            } catch (Exception e) {
                // Dự phòng nếu đường dẫn server lỗi
                bf = com.itextpdf.text.pdf.BaseFont.createFont("C:\\Windows\\Fonts\\tahoma.ttf", com.itextpdf.text.pdf.BaseFont.IDENTITY_H, com.itextpdf.text.pdf.BaseFont.EMBEDDED);
                bfBold = com.itextpdf.text.pdf.BaseFont.createFont("C:\\Windows\\Fonts\\tahomabd.ttf", com.itextpdf.text.pdf.BaseFont.IDENTITY_H, com.itextpdf.text.pdf.BaseFont.EMBEDDED);
            }

            com.itextpdf.text.Font fontTitle = new com.itextpdf.text.Font(bfBold, 16, com.itextpdf.text.Font.NORMAL);
            com.itextpdf.text.Font fontBold = new com.itextpdf.text.Font(bfBold, 10, com.itextpdf.text.Font.NORMAL);
            com.itextpdf.text.Font fontNormal = new com.itextpdf.text.Font(bf, 10, com.itextpdf.text.Font.NORMAL);

            // --- TIÊU ĐỀ ---
            com.itextpdf.text.Paragraph pTitle = new com.itextpdf.text.Paragraph("PHIẾU NHẬP KHO HÀNG HÓA", fontTitle);
            pTitle.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            pTitle.setSpacingAfter(20);
            document.add(pTitle);

            // --- THÔNG TIN CHUNG ---
            document.add(new com.itextpdf.text.Paragraph("Mã phiếu: " + imp.getId(), fontNormal));
            document.add(new com.itextpdf.text.Paragraph("Nhà cung cấp: " + (imp.getSupplierName() != null ? imp.getSupplierName() : "N/A"), fontNormal));

            if (imp.getImportDate() != null) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
                document.add(new com.itextpdf.text.Paragraph("Ngày nhập: " + sdf.format(imp.getImportDate()), fontNormal));
            }

            // --- ĐƯỜNG KẺ NÉT ĐỨT KÉO DÀI ---
            document.add(new com.itextpdf.text.Paragraph(" ", fontNormal));
            com.itextpdf.text.pdf.PdfPTable lineTable = new com.itextpdf.text.pdf.PdfPTable(1);
            lineTable.setWidthPercentage(100);
            com.itextpdf.text.pdf.PdfPCell lineCell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(""));
            lineCell.setBorder(com.itextpdf.text.Rectangle.BOTTOM);
            lineCell.setCellEvent(new com.itextpdf.text.pdf.PdfPCellEvent() {
                @Override
                public void cellLayout(com.itextpdf.text.pdf.PdfPCell cell, com.itextpdf.text.Rectangle position, com.itextpdf.text.pdf.PdfContentByte[] canvases) {
                    com.itextpdf.text.pdf.PdfContentByte cb = canvases[com.itextpdf.text.pdf.PdfPTable.LINECANVAS];
                    cb.saveState();
                    cb.setLineDash(3, 3);
                    cb.moveTo(position.getLeft(), position.getBottom());
                    cb.lineTo(position.getRight(), position.getBottom());
                    cb.stroke();
                    cb.restoreState();
                }
            });
            lineTable.addCell(lineCell);
            document.add(lineTable);
            document.add(new com.itextpdf.text.Paragraph(" ", fontNormal));

            // --- BẢNG CHI TIẾT 
            com.itextpdf.text.pdf.PdfPTable table = new com.itextpdf.text.pdf.PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4f, 2f, 1f, 2f, 2f});

            // Header
            String[] headers = {"Tên thuốc", "Mã lô", "Số lượng", "Giá nhập", "Thành tiền"};
            for (String h : headers) {
                com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(h, fontBold));
                cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
                cell.setVerticalAlignment(com.itextpdf.text.Element.ALIGN_MIDDLE);
                cell.setBackgroundColor(com.itextpdf.text.BaseColor.LIGHT_GRAY);
                cell.setPadding(8);
                table.addCell(cell);
            }

            // Nội dung
            if (details != null) {
                for (ImportDetail d : details) {
                    table.addCell(createCell(d.getProductName(), fontNormal, "left"));
                    table.addCell(createCell(d.getBatchId(), fontNormal, "center"));
                    table.addCell(createCell(String.valueOf(d.getQuantity()), fontNormal, "center"));
                    table.addCell(createCell(String.format("%,.0f", d.getImportPrice()), fontNormal, "center"));
                    table.addCell(createCell(String.format("%,.0f", d.getTotalPrice()), fontNormal, "center"));
                }
            }
            document.add(table);

            // --- TỔNG TIỀN ---
            double grandTotal = (imp.getTotalAmount() != null) ? imp.getTotalAmount().doubleValue() : 0;
            com.itextpdf.text.Paragraph total = new com.itextpdf.text.Paragraph("\nTỔNG CỘNG: " + String.format("%,.0f", grandTotal) + " VND", fontBold);
            total.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            document.add(total);

            document.close();
            out.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private com.itextpdf.text.pdf.PdfPCell createCell(String text, com.itextpdf.text.Font font, String align) {
        com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(text != null ? text : "", font));
        cell.setBorder(1);
        cell.setPadding(6);
        cell.setVerticalAlignment(com.itextpdf.text.Element.ALIGN_MIDDLE); // Căn giữa chiều dọc

        if ("center".equalsIgnoreCase(align)) {
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        } else if ("right".equalsIgnoreCase(align)) {
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
        } else {
            cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_LEFT);
        }
        return cell;
    }
}

