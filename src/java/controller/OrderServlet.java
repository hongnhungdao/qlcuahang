package controller;

import dao.*;
import model.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet(name = "OrderServlet", urlPatterns = {"/admin/orders"})
public class OrderServlet extends HttpServlet {
    
    private BatchDAO batchDAO = new BatchDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final PromotionDAO promotionDAO = new PromotionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "view";

        switch (action) {
            case "history":
                showHistory(request, response);
                break;
            case "detail":
                showOrderDetailJSON(request, response); 
                break;
            case "getCustomerInfo":
                getCustomerInfoAndPromo(request, response);
                break;
            case "promotions":
                showPromotionPage(request, response);
                break;
            case "deletePromo":
                deletePromotion(request, response);
                break;
            case "exportPDF":
                exportInvoicePDF(request, response);
                return;   
            case "view":
            default:
                showOrderPage(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        String action = request.getParameter("action");
        
        if ("addPromo".equals(action)) {
            savePromotion(request, response);
        }
        else if ("updatePromo".equals(action)) {
            updatePromotion(request, response);
        }
        else {
            saveOrder(request, response);
        }
        
    }

    // ================== QUẢN LÝ KHUYẾN MÃI (PROMOTION) ==================

    private void showPromotionPage(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Lấy các tham số từ form tìm kiếm/lọc
        String searchName = request.getParameter("searchName");
        String startDateStr = request.getParameter("startDate");
        String endDateStr = request.getParameter("endDate");

        // Gọi 1 hàm duy nhất trong DAO, truyền cả 3 tham số vào để nó tự động lọc
        List<Promotion> list = promotionDAO.searchPromotions(searchName, startDateStr, endDateStr);

        request.setAttribute("promoList", list);
        request.getRequestDispatcher("/employee/promotion.jsp").forward(request, response);
    }

    private void savePromotion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            request.setCharacterEncoding("UTF-8");
            
            // 1. Lấy tài khoản đang đăng nhập
            Employee emp = (Employee) request.getSession().getAttribute("account");
            
            // 2. CHẶN QUYỀN: Nếu chưa đăng nhập hoặc không phải ADMIN thì đuổi ra
            if (emp == null || !"Admin".equals(emp.getRole())) {
                response.sendRedirect(request.getContextPath() + "/admin/orders?action=promotions");
                return; // Dừng ngay, không cho chạy code thêm vào DB ở dưới
            }
            
            String name = request.getParameter("promoName");
            String level = request.getParameter("targetLevel");
            Date start = Date.valueOf(request.getParameter("startDate"));
            Date end = Date.valueOf(request.getParameter("endDate"));
            String gift = request.getParameter("giftDescription");
            
            // LẤY THÊM 2 CỘT ĐIỀU KIỆN MỚI
            String minAmountStr = request.getParameter("minAmount");
            String discountPercentStr = request.getParameter("discountPercent");
            
            BigDecimal minAmount = (minAmountStr != null && !minAmountStr.trim().isEmpty()) ? new BigDecimal(minAmountStr) : BigDecimal.ZERO;
            int discountPercent = (discountPercentStr != null && !discountPercentStr.trim().isEmpty()) ? Integer.parseInt(discountPercentStr) : 0;
            
            Promotion p = new Promotion();
            p.setPromoName(name);
            p.setTargetLevel(level);
            p.setStartDate(start);
            p.setEndDate(end);
            p.setGiftDescription(gift);
            p.setMinAmount(minAmount); // Cập nhật mới
            p.setDiscountPercent(discountPercent); // Cập nhật mới
            
            // Lưu EmployeeId (MaNV)
            p.setEmployeeId(emp.getEmployeeId());

            promotionDAO.addPromotion(p);
            response.sendRedirect("orders?action=promotions");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("orders?action=promotions&error=1");
        }
    }

    private void deletePromotion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 1. CHẶN QUYỀN: Kiểm tra ngay trước khi cho phép xóa
        Employee emp = (Employee) request.getSession().getAttribute("account");
        if (emp == null || !"Admin".equals(emp.getRole())) {
            response.sendRedirect(request.getContextPath() + "/admin/orders?action=promotions");
            return; // Dừng ngay, không chạy lệnh xóa
        }

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            promotionDAO.deletePromotion(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect("orders?action=promotions");
    }
    
    private void updatePromotion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // CHẶN QUYỀN: Chỉ Admin mới được phép sửa
        Employee emp = (Employee) request.getSession().getAttribute("account");
        if (emp == null || !"Admin".equals(emp.getRole())) { // Chỉnh lại in hoa cho đồng bộ với phía trên
            response.sendRedirect(request.getContextPath() + "/admin/orders?action=promotions");
            return;
        }

        try {
            request.setCharacterEncoding("UTF-8");
            
            // Lấy dữ liệu từ form
            int id = Integer.parseInt(request.getParameter("promoId"));
            String name = request.getParameter("promoName");
            String level = request.getParameter("targetLevel");
            Date start = Date.valueOf(request.getParameter("startDate"));
            Date end = Date.valueOf(request.getParameter("endDate"));
            String gift = request.getParameter("giftDescription");
            boolean active = "1".equals(request.getParameter("active")); // 1 là đang chạy, 0 là dừng

            // LẤY THÊM 2 CỘT ĐIỀU KIỆN MỚI
            String minAmountStr = request.getParameter("minAmount");
            String discountPercentStr = request.getParameter("discountPercent");
            
            BigDecimal minAmount = (minAmountStr != null && !minAmountStr.trim().isEmpty()) ? new BigDecimal(minAmountStr) : BigDecimal.ZERO;
            int discountPercent = (discountPercentStr != null && !discountPercentStr.trim().isEmpty()) ? Integer.parseInt(discountPercentStr) : 0;

            // Gán vào Object
            Promotion p = new Promotion();
            p.setPromoId(id);
            p.setPromoName(name);
            p.setTargetLevel(level);
            p.setStartDate(start);
            p.setEndDate(end);
            p.setGiftDescription(gift);
            p.setActive(active);
            p.setMinAmount(minAmount); // Cập nhật mới
            p.setDiscountPercent(discountPercent); // Cập nhật mới
            p.setEmployeeId(emp.getEmployeeId()); // Cập nhật người sửa cuối cùng

            // Gọi DAO để update
            promotionDAO.updatePromotion(p);
            
            response.sendRedirect("orders?action=promotions");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("orders?action=promotions&error=1");
        }
    }

    private void getCustomerInfoAndPromo(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String phone = request.getParameter("phone");
        String name = customerDAO.getCustomerNameByPhone(phone); 
        String level = customerDAO.getMemberLevelByPhone(phone);
        
        // CẬP NHẬT: Trả về danh sách Khuyến mãi thay vì chỉ 1 chuỗi
        // Nếu level null (khách chưa đăng ký), hệ thống vẫn lấy các chương trình dành cho "Tất cả"
        List<Promotion> promos = promotionDAO.getAvailablePromotions(level != null ? level : "Tất cả");

        // Đổi thành Map<String, Object> để chứa danh sách object thay vì chỉ string
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("custName", name != null ? name : "");
        data.put("rank", level != null ? level : "");
        data.put("promos", promos); 

        response.getWriter().write(new Gson().toJson(data));
    }

    // ================== QUẢN LÝ HÓA ĐƠN (ORDER) ==================

    private void showOrderPage(HttpServletRequest request, HttpServletResponse response) 
                throws ServletException, IOException {

            HttpSession session = request.getSession();
            Employee emp = (Employee) session.getAttribute("account");
            if (emp == null) {
                response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
                return;
            }

            List<Batch> batchList = batchDAO.getActiveBatchesOrderByExpiry(); 
            
            String newOrderId = orderDAO.generateNewOrderId();
            request.setAttribute("newOrderId", newOrderId);
            request.setAttribute("batchList", batchList);

            request.getRequestDispatcher("/employee/order.jsp").forward(request, response);
    }

    private void showHistory(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        if (startDate == null || startDate.isEmpty()) startDate = java.time.LocalDate.now().toString();
        if (endDate == null || endDate.isEmpty()) endDate = java.time.LocalDate.now().toString();

        List<Order> history = orderDAO.getOrderHistory(startDate, endDate);
        request.setAttribute("history", history);
        request.getRequestDispatcher("/employee/order-history.jsp").forward(request, response);
    }

    /**
     * Trả về gói dữ liệu gồm cả thông tin đơn hàng và chi tiết
     */
    private void showOrderDetailJSON(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String orderId = request.getParameter("orderId"); 
        
        // 1. Lấy thông tin chung của hóa đơn 
        Order order = orderDAO.getOrderById(orderId);
        
        // 2. Lấy danh sách sản phẩm chi tiết
        List<OrderDetail> details = orderDAO.getDetailsByOrderId(orderId);
        
        // 3. Đóng gói vào Map để tạo cấu trúc { "order": ..., "details": ... }
        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("order", order);
        dataResponse.put("details", details);
        
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(new Gson().toJson(dataResponse));
    }

    private void saveOrder(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        Employee emp = (Employee) session.getAttribute("account");
        
        if (emp == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
            return;
        }

        String invoiceId = orderDAO.generateNewOrderId(); 
        String customerPhone = request.getParameter("customerPhone");
        if (customerPhone != null) customerPhone = customerPhone.trim();
        
        String customerName = request.getParameter("customerName");

        String paymentMethodRaw = request.getParameter("paymentMethod"); // Lấy "Cash" hoặc "Transfer"
    
        // MỚI: Chuyển đổi giá trị sang tiếng Việt để lưu vào Database
        String paymentMethodVN = "Tiền mặt"; 
        if ("Transfer".equals(paymentMethodRaw)) {
            paymentMethodVN = "Chuyển khoản";
        }
        String cartJson = request.getParameter("cartData");
        
        String promoGift = request.getParameter("promoGiftInput");
        if (promoGift == null || promoGift.trim().isEmpty()) {
            promoGift = "Không có";
        }
        
        BigDecimal totalAmount;
        try {
            String totalStr = request.getParameter("totalAmount");
            totalStr = totalStr.replaceAll("[^0-9]", "");
            totalAmount = new BigDecimal(totalStr);
        } catch (Exception e) {
            totalAmount = BigDecimal.ZERO;
        }

        if (cartJson == null || cartJson.isEmpty() || cartJson.equals("[]")) {
            response.getWriter().print("<script>alert('Giỏ hàng trống!'); window.history.back();</script>");
            return;
        }

        String customerId = customerDAO.getMaKHByPhone(customerPhone);
        if (customerId == null || customerId.trim().isEmpty()) {
            customerId = customerDAO.generateNewMaKH();
            customerDAO.insertCustomer(customerId, customerName, customerPhone);
        }

        Gson gson = new Gson();
        List<OrderDetail> details = gson.fromJson(cartJson, new TypeToken<List<OrderDetail>>(){}.getType());

        Timestamp now = new Timestamp(System.currentTimeMillis());

        Order newOrder = new Order();
        newOrder.setOrderId(invoiceId);
        newOrder.setEmployeeId(emp.getEmployeeId()); 
        newOrder.setCustomerId(customerId);
        newOrder.setTotalAmount(totalAmount);
        newOrder.setOrderDate(now);
        newOrder.setpromoGift(promoGift); 
        newOrder.setPaymentMethod(paymentMethodVN);
        
        boolean success = orderDAO.insertOrder(newOrder, details, emp.getEmployeeId());        
        
        if (success) {
            request.setAttribute("orderId", invoiceId);
            request.setAttribute("customerName", customerName);
            request.setAttribute("phone", customerPhone);
            request.setAttribute("sellerName", emp.getFullName());
            request.setAttribute("total", totalAmount);
            request.setAttribute("details", details);
            request.setAttribute("paymentMethod", paymentMethodVN);
            request.setAttribute("currentDate", now);
            request.setAttribute("promoGift", promoGift);
            
            request.getRequestDispatcher("/employee/print-invoice.jsp").forward(request, response);
        } else {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().print("<script>alert('LỖI: Không thể lưu hóa đơn. Có thể do: 1. Sai mã thuốc/lô. 2. Số lượng tồn không đủ. 3. Kết nối DB.'); window.history.back();</script>");
        }
    }
 
    private void exportInvoicePDF(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String orderId = request.getParameter("orderId");
        Order order = orderDAO.getOrderById(orderId);
        List<OrderDetail> details = orderDAO.getDetailsByOrderId(orderId);

        if (order == null) return;

        response.reset();
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=HoaDon_" + orderId + ".pdf");

        com.itextpdf.text.Rectangle pageSize = new com.itextpdf.text.Rectangle(226, 800);
        com.itextpdf.text.Document document = new com.itextpdf.text.Document(pageSize, 10, 10, 10, 10);
        
        // --- KHAI BÁO ĐƯỜNG KẺ NÉT ĐỨT TỰ ĐỘNG ---
        com.itextpdf.text.pdf.draw.DottedLineSeparator dottedline = new com.itextpdf.text.pdf.draw.DottedLineSeparator();
        dottedline.setLineWidth(1f);
        dottedline.setGap(2f);
        try (java.io.OutputStream out = response.getOutputStream()) {
            com.itextpdf.text.pdf.PdfWriter.getInstance(document, out);
            document.open();

            // Lấy đường dẫn vật lý đến file font
            String fontPath = getServletContext().getRealPath("/fonts/arial.ttf");

            // Nếu bạn đổi sang font khác (như tahoma.ttf) thì nhớ sửa tên ở đây
            com.itextpdf.text.pdf.BaseFont bf;
            try {
                // Ép dùng IDENTITY_H và EMBEDDED = true
                bf = com.itextpdf.text.pdf.BaseFont.createFont(fontPath, com.itextpdf.text.pdf.BaseFont.IDENTITY_H, com.itextpdf.text.pdf.BaseFont.EMBEDDED);
            } catch (Exception e) {
                // Nếu vẫn lỗi đường dẫn, dùng font mặc định của hệ thống (Windows)
                bf = com.itextpdf.text.pdf.BaseFont.createFont("C:\\Windows\\Fonts\\arial.ttf", com.itextpdf.text.pdf.BaseFont.IDENTITY_H, com.itextpdf.text.pdf.BaseFont.EMBEDDED);
            }

            com.itextpdf.text.Font fontTitle = new com.itextpdf.text.Font(bf, 11, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font fontBold = new com.itextpdf.text.Font(bf, 8, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font fontNormal = new com.itextpdf.text.Font(bf, 8, com.itextpdf.text.Font.NORMAL);
            com.itextpdf.text.Font fontItalic = new com.itextpdf.text.Font(bf, 7, com.itextpdf.text.Font.ITALIC);

            // --- VẼ NỘI DUNG (Sử dụng Paragraph có Leading để tránh dính chữ) ---
            com.itextpdf.text.Paragraph pName = new com.itextpdf.text.Paragraph("NHÀ THUỐC VƯƠNG HƯƠNG", fontTitle);
            pName.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            document.add(pName);

            com.itextpdf.text.Paragraph pAddr = new com.itextpdf.text.Paragraph("ĐC: 162A Tổ 12, Hà Trung, Hà Lầm, Quảng Ninh\nSĐT: 0976.535.189", fontNormal);
            pAddr.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            pAddr.setLeading(10);
            document.add(pAddr);

            //document.add(new com.itextpdf.text.Paragraph("\nHÓA ĐƠN BÁN LẺ", fontBold));
            com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("\nHÓA ĐƠN BÁN LẺ", fontBold);
            title.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            title.setSpacingAfter(5);
            document.add(title);

            // Thông tin đơn hàng
            document.add(new com.itextpdf.text.Paragraph("Số phiếu: " + orderId, fontNormal));
            document.add(new com.itextpdf.text.Paragraph("Ngày: " + new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(order.getOrderDate()), fontNormal));
            document.add(new com.itextpdf.text.Paragraph("Khách: " + (order.getCustomerName() != null ? order.getCustomerName() : "Khách lẻ"), fontNormal));
            document.add(new com.itextpdf.text.Paragraph("Thu ngân: " + (order.getEmployeeName() != null ? order.getEmployeeName() : "Admin"), fontNormal));

            document.add(new com.itextpdf.text.Chunk(dottedline));
            // Bảng chi tiết
            com.itextpdf.text.pdf.PdfPTable table = new com.itextpdf.text.pdf.PdfPTable(3);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3.5f, 1, 2});

            table.addCell(createCell("Tên thuốc", fontBold, false));
            table.addCell(createCell("SL", fontBold, true));
            table.addCell(createCell("T.Tiền", fontBold, true));

            for (OrderDetail item : details) {
                table.addCell(createCell(item.getProductName(), fontNormal, false));
                table.addCell(createCell(String.valueOf(item.getQuantity()), fontNormal, true));
                table.addCell(createCell(String.format("%,.0f", item.getTotalPrice()), fontNormal, true));

                // Đơn vị x Đơn giá
                com.itextpdf.text.pdf.PdfPCell sub = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(item.getUnit() + " x " + String.format("%,.0f", item.getPrice()), fontItalic));
                sub.setColspan(3);
                sub.setBorder(0);
                sub.setPaddingBottom(4);
                table.addCell(sub);
            }
            document.add(table);
            document.add(new com.itextpdf.text.Chunk(dottedline));
            // Quà tặng & Tổng
            if (order.getpromoGift() != null && !order.getpromoGift().equals("Không có")) {
                document.add(new com.itextpdf.text.Paragraph("Quà tặng: " + order.getpromoGift(), fontBold));
            }
            if (order.getPaymentMethod() != null) {
                document.add(new com.itextpdf.text.Paragraph("Thanh toán: " + order.getPaymentMethod(), fontNormal));
            }
            
            com.itextpdf.text.Paragraph total = new com.itextpdf.text.Paragraph("\nTỔNG: " + String.format("%,.0f", order.getTotalAmount()) + " VND", fontBold);
            total.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            document.add(total);

            com.itextpdf.text.Paragraph footer = new com.itextpdf.text.Paragraph("\nCảm ơn quý khách đã tin tưởng!\nHẹn gặp lại quý khách!", fontItalic);
            footer.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            footer.setLeading(10);
            document.add(footer);

            document.close();
            out.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //  hàm createCell 
    private com.itextpdf.text.pdf.PdfPCell createCell(String text, com.itextpdf.text.Font font, boolean alignRight) {
        com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(text, font));
        cell.setBorder(0);
        if (alignRight) cell.setHorizontalAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
        return cell;
    }
}