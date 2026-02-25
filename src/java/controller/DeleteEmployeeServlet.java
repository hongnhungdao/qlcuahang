package controller;

import dao.EmployeeDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "DeleteEmployeeServlet", urlPatterns = {"/delete"})
public class DeleteEmployeeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = request.getParameter("id"); // Lấy mã nhân viên cần xóa
        
        EmployeeDAO dao = new EmployeeDAO();
        dao.deleteEmployee(id); // Gọi hàm xóa bạn đã viết trong DAO
        
        // Sau khi xóa xong, quay lại trang quản lý để cập nhật danh sách
        response.sendRedirect("manager-employee"); 
    }
}