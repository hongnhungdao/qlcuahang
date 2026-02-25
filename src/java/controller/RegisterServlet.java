package controller;

import dao.EmployeeDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        EmployeeDAO dao = new EmployeeDAO();
        request.setAttribute("nextID", dao.getNextEmployeeID());
        request.getRequestDispatcher("register.jsp").forward(request, response);
    }

    @Override
        protected void doPost(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            // PHẢI CÓ DÒNG NÀY ĐẦU TIÊN để nhận Tiếng Việt từ Form
            request.setCharacterEncoding("UTF-8");

            String id = request.getParameter("id");
            String name = request.getParameter("fullname");
            String phone = request.getParameter("phone");
            String user = request.getParameter("user");
            String pass = request.getParameter("pass");
            String role = request.getParameter("role");

            EmployeeDAO dao = new EmployeeDAO();
            if (dao.checkUserExist(user)) {
                request.setAttribute("error", "Username đã tồn tại!");
                request.setAttribute("nextID", id); 
                request.getRequestDispatcher("register.jsp").forward(request, response);
            } else {
                if (dao.registerEmployee(id, name, phone, user, pass, role)) {
                    request.setAttribute("mess", "Đăng ký thành công nhân viên: " + name); 
                    request.getRequestDispatcher("home").forward(request, response);
                } else {
                    request.setAttribute("error", "Lỗi đăng ký!");
                    request.getRequestDispatcher("register.jsp").forward(request, response);
                }
            }
        }
}