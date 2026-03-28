package controller;

import dao.EmployeeDAO;
import model.Employee;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "AuthServlet", urlPatterns = {"/auth"})
public class AuthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        if (action == null || action.trim().isEmpty()) {
            action = "login";
        }

        if (action.equals("login")) {
            request.getRequestDispatcher("auth/login.jsp").forward(request, response);
        } 
        else if (action.equals("forgot")) {
            request.getRequestDispatcher("auth/forgot-password.jsp").forward(request, response);
        } 
        else if (action.equals("logout")) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + "/auth");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        EmployeeDAO dao = new EmployeeDAO();

        if ("login".equals(action)) {
            // Lấy dữ liệu từ thẻ input name="user" và name="pass"
            String user = request.getParameter("user");
            String pass = request.getParameter("pass");
            
            Employee emp = dao.login(user, pass);

            if (emp != null) {
                HttpSession session = request.getSession();
                session.setAttribute("account", emp);
                // Chuyển hướng sang trang chủ sau khi login thành công
                response.sendRedirect(request.getContextPath() + "/home");
            } else {
                // Nếu sai, gửi thông báo lỗi về lại trang login
                request.setAttribute("error", "Tên đăng nhập hoặc mật khẩu không chính xác!");
                request.getRequestDispatcher("auth/login.jsp").forward(request, response);
            }
        } 
        else if ("forgot".equals(action)) {
            String user = request.getParameter("user");
            String phone = request.getParameter("phone");
            
            if (dao.checkAccount(user, phone)) {
                dao.changePassword(user, "123"); 
                request.setAttribute("mess", "Mật khẩu đã được đặt lại là '123'.");
                request.getRequestDispatcher("auth/login.jsp").forward(request, response);
            } else {
                request.setAttribute("error", "Thông tin không chính xác!");
                request.getRequestDispatcher("auth/forgot-password.jsp").forward(request, response);
            }
        }
    }
}