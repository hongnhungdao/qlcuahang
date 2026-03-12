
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

    private final OrderDAO oDao = new OrderDAO();
    private final ProductDAO pDao = new ProductDAO();
    private final CustomerDAO cDao = new CustomerDAO();
    private final PromotionDAO promoDao = new PromotionDAO();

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

    // ================== QUẢN LÝ KHUYẾN MÃI ==================

    private void showPromotionPage(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        List<Promotion> list = promoDao.getAllPromotions();
        request.setAttribute("promoList", list);
        request.getRequestDispatcher("/employee/promotion.jsp").forward(request, response);
    }

    private void savePromotion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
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
            p.setCreator(emp != null ? emp.getFullName() : "Unknown");

            promoDao.addPromotion(p);
            response.sendRedirect("orders?action=promotions");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("orders?action=promotions&error=1");
        }
    }

    private void deletePromotion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        promoDao.deletePromotion(id);
        response.sendRedirect("orders?action=promotions");
    }

    private void getCustomerInfoAndPromo(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String phone = request.getParameter("phone");
        String name = cDao.getCustomerNameByPhone(phone); 
        String level = cDao.getMemberLevelByPhone(phone);
        System.out.println("DEBUG: Phone: " + phone + " | Level: [" + level + "]"); // Xem level là gì
        String gift = (level != null) ? promoDao.getGiftByMemberLevel(level) : "";
        System.out.println("DEBUG: Gift tìm thấy: [" + gift + "]");

        java.util.Map<String, String> data = new java.util.HashMap<>();
        data.put("custName", name != null ? name : "");
        data.put("gift", gift != null ? gift : "");

        response.getWriter().write(new com.google.gson.Gson().toJson(data));
    }

    // ================== QUẢN LÝ HÓA ĐƠN ==================

    private void showOrderPage(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Employee emp = (Employee) session.getAttribute("account");
        if (emp == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        List<Product> list = pDao.getAllProducts();
        request.setAttribute("productList", list);
        request.getRequestDispatcher("/employee/order.jsp").forward(request, response);
    }

    private void showHistory(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        if (startDate == null || startDate.isEmpty()) startDate = java.time.LocalDate.now().toString();
        if (endDate == null || endDate.isEmpty()) endDate = java.time.LocalDate.now().toString();

        List<Order> history = oDao.getOrderHistory(startDate, endDate);
        request.setAttribute("history", history);
        request.getRequestDispatcher("/employee/order-history.jsp").forward(request, response);
    }

    private void showOrderDetailJSON(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String maHD = request.getParameter("maHD");
        List<OrderDetail> details = oDao.getDetailsByMaHD(maHD);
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

        String maHD = oDao.generateNewMaHD(); 
        Timestamp now = new Timestamp(System.currentTimeMillis());
        String sdtKH = request.getParameter("sdtKH");
        String tenKH = request.getParameter("tenKH");
        String cartJson = request.getParameter("cartData");
        
        // --- BỔ SUNG: Lấy nội dung quà tặng từ input ẩn ---
        String quaTang = request.getParameter("promoGiftInput"); 

        if (cartJson == null || cartJson.trim().isEmpty() || cartJson.equals("[]")) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().print("<script>alert('Giỏ hàng trống!'); window.history.back();</script>");
            return;
        }

        double rawTotal = 0;
        try { rawTotal = Double.parseDouble(request.getParameter("totalAmount")); } catch (Exception e) {}

        String maKH = cDao.getMaKHByPhone(sdtKH);
        if (maKH == null || maKH.isEmpty()) {
            maKH = cDao.generateNewMaKH();
            cDao.insertCustomer(maKH, tenKH, sdtKH);
        }

        List<OrderDetail> details = new Gson().fromJson(cartJson, new TypeToken<List<OrderDetail>>(){}.getType());

        // --- CẬP NHẬT: Thêm tham số quaTang vào hàm insertOrder ---
        // Lưu ý: Bạn cần sửa hàm insertOrder trong OrderDAO để nhận thêm tham số này
        if (oDao.insertOrder(maHD, emp.getEmployeeId(), maKH, rawTotal, details, now, quaTang)) {
            request.setAttribute("maHD", maHD);
            request.setAttribute("tenKH", tenKH);
            request.setAttribute("sdtKH", sdtKH);
            request.setAttribute("total", rawTotal);
            request.setAttribute("details", details);
            request.setAttribute("currentDate", now);
            // Gửi quà tặng sang trang in hóa đơn
            request.setAttribute("quaTang", quaTang); 
            
            request.getRequestDispatcher("/employee/print-invoice.jsp").forward(request, response);
        } else {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().print("<script>alert('Lỗi lưu hóa đơn!'); window.history.back();</script>");
        }
    }
}