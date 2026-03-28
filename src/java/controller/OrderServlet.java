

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
                showOrderDetailJSON(request, response); // Phương thức đã sửa bên dưới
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
        } else {
            saveOrder(request, response);
        }
    }

    // ================== QUẢN LÝ KHUYẾN MÃI (PROMOTION) ==================

    private void showPromotionPage(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String startDateStr = request.getParameter("startDate");
        String endDateStr = request.getParameter("endDate");

        List<Promotion> list;
        if (startDateStr != null && !startDateStr.isEmpty() && endDateStr != null && !endDateStr.isEmpty()) {
            list = promotionDAO.getPromotionsByDate(startDateStr, endDateStr);
        } else {
            list = promotionDAO.getAllPromotions();
        }

        request.setAttribute("promoList", list);
        request.getRequestDispatcher("/employee/promotion.jsp").forward(request, response);
    }

    private void savePromotion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            request.setCharacterEncoding("UTF-8");
            String name = request.getParameter("promoName");
            String level = request.getParameter("targetLevel");
            Date start = Date.valueOf(request.getParameter("startDate"));
            Date end = Date.valueOf(request.getParameter("endDate"));
            String gift = request.getParameter("giftDescription");
            
            Employee emp = (Employee) request.getSession().getAttribute("account");
            
            Promotion p = new Promotion();
            p.setPromoName(name);
            p.setTargetLevel(level);
            p.setStartDate(start);
            p.setEndDate(end);
            p.setGiftDescription(gift);
            p.setCreator(emp != null ? emp.getFullName() : "Admin");

            promotionDAO.addPromotion(p);
            response.sendRedirect("orders?action=promotions");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("orders?action=promotions&error=1");
        }
    }

    private void deletePromotion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            promotionDAO.deletePromotion(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect("orders?action=promotions");
    }

    private void getCustomerInfoAndPromo(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String phone = request.getParameter("phone");
        String name = customerDAO.getCustomerNameByPhone(phone); 
        String level = customerDAO.getMemberLevelByPhone(phone);
        
        String gift = (level != null) ? promotionDAO.getGiftByMemberLevel(level) : "";

        java.util.Map<String, String> data = new java.util.HashMap<>();
        data.put("custName", name != null ? name : "");
        data.put("gift", gift != null ? gift : "");

        response.getWriter().write(new Gson().toJson(data));
    }

    // ================== QUẢN LÝ HÓA ĐƠN (ORDER) ==================

    private void showOrderPage(HttpServletRequest request, HttpServletResponse response) 
                throws ServletException, IOException {

            HttpSession session = request.getSession();
            Employee emp = (Employee) session.getAttribute("account");
            if (emp == null) {
                response.sendRedirect(request.getContextPath() + "/login.jsp");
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
     * PHẦN CHỈNH SỬA CHÍNH: Trả về gói dữ liệu gồm cả thông tin đơn hàng và chi tiết
     */
    private void showOrderDetailJSON(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String orderId = request.getParameter("orderId"); 
        
        // 1. Lấy thông tin chung của hóa đơn (Đảm bảo OrderDAO.getOrderById đã JOIN lấy tên NV, KH)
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
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String invoiceId = orderDAO.generateNewOrderId(); 
        String customerPhone = request.getParameter("customerPhone");
        if (customerPhone != null) customerPhone = customerPhone.trim();
        
        String customerName = request.getParameter("customerName");
        String paymentMethod = request.getParameter("paymentMethod");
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

        boolean success = orderDAO.insertOrder(newOrder, details, emp.getEmployeeId());        
        
        if (success) {
            request.setAttribute("orderId", invoiceId);
            request.setAttribute("customerName", customerName);
            request.setAttribute("phone", customerPhone);
            request.setAttribute("sellerName", emp.getFullName());
            request.setAttribute("total", totalAmount);
            request.setAttribute("details", details);
            request.setAttribute("paymentMethod", paymentMethod);
            request.setAttribute("currentDate", now);
            request.setAttribute("promoGift", promoGift);
            
            request.getRequestDispatcher("/employee/print-invoice.jsp").forward(request, response);
        } else {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().print("<script>alert('LỖI: Không thể lưu hóa đơn. Có thể do: 1. Sai mã thuốc/lô. 2. Số lượng tồn không đủ. 3. Kết nối DB.'); window.history.back();</script>");
        }
    }
}