
package controller;

import dao.*;
import model.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import java.sql.Date;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet(name = "OrderServlet", urlPatterns = {"/admin/orders"})
public class OrderServlet extends HttpServlet {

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

    // CHỈ GIỮ LẠI 1 HÀM NÀY DUY NHẤT ĐỂ LỌC THEO NGÀY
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
        List<Product> list = productDAO.getAllProducts();
        request.setAttribute("productList", list);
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

    private void showOrderDetailJSON(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String orderId = request.getParameter("orderId"); 
        List<OrderDetail> details = orderDAO.getDetailsByMaHD(orderId);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(new Gson().toJson(details));
    }

    private void saveOrder(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        Employee emp = (Employee) session.getAttribute("account");
        
        if (emp == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String invoiceId = request.getParameter("invoiceId");
        String customerPhone = request.getParameter("customerPhone");
        String customerName = request.getParameter("customerName");
        String paymentMethod = request.getParameter("paymentMethod");
        String cartJson = request.getParameter("cartData");
        String promoGift = request.getParameter("promoGiftInput"); 
        
        double totalAmount = 0;
        try { 
            totalAmount = Double.parseDouble(request.getParameter("totalAmount")); 
        } catch (Exception e) {
            totalAmount = 0;
        }

        if (cartJson == null || cartJson.isEmpty() || cartJson.equals("[]")) {
            response.getWriter().print("<script>alert('Giỏ hàng trống!'); window.history.back();</script>");
            return;
        }

        String customerId = customerDAO.getMaKHByPhone(customerPhone);
        if (customerId == null || customerId.isEmpty()) {
            customerId = customerDAO.generateNewMaKH();
            customerDAO.insertCustomer(customerId, customerName, customerPhone);
        }

        List<OrderDetail> details = new Gson().fromJson(cartJson, new TypeToken<List<OrderDetail>>(){}.getType());
        Timestamp now = new Timestamp(System.currentTimeMillis());

        boolean success = orderDAO.insertOrder(invoiceId, emp.getEmployeeId(), customerId, totalAmount, details, now, promoGift);

        if (success) {
            request.setAttribute("orderId", invoiceId);
            request.setAttribute("customerName", customerName);
            request.setAttribute("phone", customerPhone);
            request.setAttribute("total", totalAmount);
            request.setAttribute("details", details);
            request.setAttribute("paymentMethod", paymentMethod);
            request.setAttribute("currentDate", now);
            request.setAttribute("promoGift", promoGift);
            request.getRequestDispatcher("/employee/print-invoice.jsp").forward(request, response);
        } else {
            response.getWriter().print("<script>alert('Lỗi lưu Database!'); window.history.back();</script>");
        }
    }
}