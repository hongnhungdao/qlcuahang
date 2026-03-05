package controller;

import dao.*;
import model.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet(name = "OrderServlet", urlPatterns = {"/admin/orders"})
public class OrderServlet extends HttpServlet {

    private final OrderDAO oDao = new OrderDAO();
    private final ProductDAO pDao = new ProductDAO();
    private final CustomerDAO cDao = new CustomerDAO();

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
            case "getCustomer":
                getCustomerNameByPhone(request, response);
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
        // THIẾT LẬP ENCODING NGAY ĐẦU ĐỂ TRÁNH LỖI TIẾNG VIỆT
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        saveOrder(request, response);
    }

    // 1. Hiển thị trang lập hóa đơn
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

    // 2. Tra cứu lịch sử
    private void showHistory(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        if (startDate == null || startDate.isEmpty()) startDate = java.time.LocalDate.now().toString();
        if (endDate == null || endDate.isEmpty()) endDate = java.time.LocalDate.now().toString();

        List<Order> history = oDao.getOrderHistory(startDate, endDate);
        request.setAttribute("history", history);
        request.setAttribute("startDate", startDate);
        request.setAttribute("endDate", endDate);
        
        request.getRequestDispatcher("/employee/order-history.jsp").forward(request, response);
    }

    // 3. Lấy tên khách hàng bằng AJAX
    private void getCustomerNameByPhone(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String phone = request.getParameter("phone");
        String name = cDao.getCustomerNameByPhone(phone); 
        
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write(name != null ? name : "");
    }

    // 4. Lấy chi tiết đơn hàng dạng JSON
    private void showOrderDetailJSON(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String maHD = request.getParameter("maHD");
        List<OrderDetail> details = oDao.getDetailsByMaHD(maHD);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(new Gson().toJson(details));
    }

    // 5. Lưu hóa đơn
    private void saveOrder(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        Employee emp = (Employee) session.getAttribute("account");

        if (emp == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        // LẤY MÃ HÓA ĐƠN MỚI
        String maHD = oDao.generateNewMaHD(); 
        
        // KIỂM TRA MÃ HÓA ĐƠN TẠI ĐÂY (Nhìn vào tab Output/Console của NetBeans)
        System.out.println(">>> LOG: MaHD vua tao la: " + maHD);

        Timestamp now = new Timestamp(System.currentTimeMillis());
        String sdtKH = request.getParameter("sdtKH");
        String tenKH = request.getParameter("tenKH");
        String cartJson = request.getParameter("cartData");

        // Kiểm tra nếu giỏ hàng rỗng
        if (cartJson == null || cartJson.trim().isEmpty() || cartJson.equals("[]")) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().print("<script>alert('Giỏ hàng trống!'); window.history.back();</script>");
            return;
        }

        double rawTotal = 0;
        try {
            rawTotal = Double.parseDouble(request.getParameter("totalAmount"));
        } catch (Exception e) { e.printStackTrace(); }

        String maKH = cDao.getMaKHByPhone(sdtKH);
        if (maKH == null || maKH.isEmpty()) {
            maKH = cDao.generateNewMaKH();
            cDao.insertCustomer(maKH, tenKH, sdtKH);
        }

        List<OrderDetail> details = new Gson().fromJson(cartJson, new TypeToken<List<OrderDetail>>(){}.getType());

        if (oDao.insertOrder(maHD, emp.getEmployeeId(), maKH, rawTotal, details, now)) {
            request.setAttribute("maHD", maHD);
            request.setAttribute("tenKH", tenKH);
            request.setAttribute("sdtKH", sdtKH);
            request.setAttribute("total", rawTotal);
            request.setAttribute("details", details);
            request.setAttribute("currentDate", now);

            request.getRequestDispatcher("/employee/print-invoice.jsp").forward(request, response);
        } else {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().print("<script>alert('Lỗi lưu hóa đơn! Kiểm tra lại tồn kho.'); window.history.back();</script>");
        }
    }
}