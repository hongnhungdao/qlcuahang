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
        
        // Nếu gõ /auth hoặc /auth/ thì mặc định hiển thị trang login
        if (action == null || action.isEmpty()) {
            action = "login";
        }

        if (action.equals("login")) {
            // ĐƯỜNG DẪN NÀY QUAN TRỌNG: login.jsp phải nằm trong thư mục auth
            request.getRequestDispatcher("auth/login.jsp").forward(request, response);
        } else if (action.equals("forgot")) {
            request.getRequestDispatcher("auth/forgot-password.jsp").forward(request, response);
        } else if (action.equals("logout")) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + "/auth?action=login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        EmployeeDAO dao = new EmployeeDAO();

        if ("login".equals(action)) {
            String user = request.getParameter("user");
            String pass = request.getParameter("pass");
            Employee emp = dao.login(user, pass);

            if (emp != null) {
                HttpSession session = request.getSession();
                session.setAttribute("account", emp);
                response.sendRedirect(request.getContextPath() + "/home");
            } else {
                request.setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng!");
                request.getRequestDispatcher("auth/login.jsp").forward(request, response);
            }
        }
    }
}