package controller;

import dao.EmployeeDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ForgotPasswordServlet", urlPatterns = {"/forgotpassword"})
public class ForgotPasswordServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Nếu người dùng truy cập trực tiếp bằng link, chuyển về trang forgot-password.jsp
        request.getRequestDispatcher("forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        // 1. Nhận dữ liệu từ Form (user và phone phải khớp với name trong thẻ <input>)
        String user = request.getParameter("user");
        String phone = request.getParameter("phone");
        
        EmployeeDAO dao = new EmployeeDAO();
        
        // 2. Kiểm tra tài khoản trong bảng nhanvien
        boolean isExist = dao.checkAccount(user, phone);
        
        if (isExist) {
            // 3. Nếu khớp thông tin, reset mật khẩu về mặc định
            dao.resetPassword(user);
            request.setAttribute("mess", "Đặt lại thành công! Mật khẩu mới là: 123456");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        } else {
            // 4. Nếu sai thông tin, báo lỗi quay lại trang quên mật khẩu
            request.setAttribute("error", "Tên đăng nhập hoặc số điện thoại không khớp!");
            request.getRequestDispatcher("forgot-password.jsp").forward(request, response);
        }
    }
}