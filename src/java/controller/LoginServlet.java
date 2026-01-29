package controller;

import dao.EmployeeDAO;
import model.Employee;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    // THÊM HÀM NÀY: Xử lý khi người dùng vào link trực tiếp bằng trình duyệt
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    // GIỮ NGUYÊN HÀM NÀY: Xử lý khi nhấn nút SIGN IN trên Form
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String user = request.getParameter("username");
        String pass = request.getParameter("password");
        
        EmployeeDAO dao = new EmployeeDAO();
        Employee emp = dao.login(user, pass);
        
        if (emp != null) {
            HttpSession session = request.getSession();
            session.setAttribute("employeeAccount", emp);
            response.sendRedirect("admin/products"); 
        } else {
            request.setAttribute("errorMessage", "Invalid login details!");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}