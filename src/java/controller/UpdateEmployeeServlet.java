package controller;

import dao.EmployeeDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "UpdateEmployeeServlet", urlPatterns = {"/update-employee-action"})
public class UpdateEmployeeServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8"); // Đảm bảo không lỗi Tiếng Việt
        
        String id = request.getParameter("id");
        String name = request.getParameter("fullname");
        String phone = request.getParameter("phone");
        String role = request.getParameter("role");

        EmployeeDAO dao = new EmployeeDAO();
        if (dao.updateEmployee(id, name, phone, role)) {
            request.setAttribute("mess", "Cập nhật thành công nhân viên " + id);
            // Quay lại trang danh sách sau khi sửa xong
            request.getRequestDispatcher("manager-employee").forward(request, response);
        } else {
            response.sendRedirect("manager-employee?error=1");
        }
    }
}