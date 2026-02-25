package controller;

import dao.EmployeeDAO;
import model.Employee;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "LoadEmployeeServlet", urlPatterns = {"/edit"})
public class LoadEmployeeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = request.getParameter("id"); // Lấy mã nhân viên từ link "Sửa"
        
        EmployeeDAO dao = new EmployeeDAO();
        // Bạn cần viết thêm hàm getEmployeeByID trong DAO
        Employee e = dao.getEmployeeByID(id); 
        
        request.setAttribute("emp", e);
        // Chuyển sang một trang JSP mới để sửa (ví dụ: update_employee.jsp)
        request.getRequestDispatcher("update_employee.jsp").forward(request, response);
    }
}