package controller;

import dao.EmployeeDAO;
import model.Employee;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession; // Cần import để dùng session

@WebServlet(name = "ChangePassServlet", urlPatterns = {"/changepass"})
public class ChangePassServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Chuyển hướng người dùng sang trang thay đổi mật khẩu
        request.getRequestDispatcher("changepass.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Thiết lập Encoding để tránh lỗi font Tiếng Việt
        request.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession();
        Employee acc = (Employee) session.getAttribute("account");

        // Nếu chưa đăng nhập mà truy cập trang này thì đẩy về login
        if (acc == null) {
            response.sendRedirect("login");
            return;
        }

        String oldPass = request.getParameter("oldPass");
        String newPass = request.getParameter("newPass");
        String confirmPass = request.getParameter("confirmPass");

        EmployeeDAO dao = new EmployeeDAO();

        // 1. Kiểm tra mật khẩu cũ
        if (!acc.getPassword().equals(oldPass)) {
            request.setAttribute("error", "Mật khẩu cũ không chính xác!");
            request.getRequestDispatcher("changepass.jsp").forward(request, response);
        } 
        // 2. Kiểm tra mật khẩu mới và xác nhận
        else if (!newPass.equals(confirmPass)) {
            request.setAttribute("error", "Mật khẩu xác nhận không khớp!");
            request.getRequestDispatcher("changepass.jsp").forward(request, response);
        } 
        // 3. Thực hiện cập nhật vào CSDL
        else {
            if (dao.changePassword(acc.getUsername(), newPass)) {
                acc.setPassword(newPass); // Cập nhật session hiện tại
                request.setAttribute("mess", "Thay đổi mật khẩu thành công!");
                request.getRequestDispatcher("home").forward(request, response);
            } else {
                request.setAttribute("error", "Lỗi cập nhật mật khẩu!");
                request.getRequestDispatcher("changepass.jsp").forward(request, response);
            }
        }
    }
}