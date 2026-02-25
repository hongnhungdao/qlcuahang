package controller;

import dao.EmployeeDAO;
import model.Employee;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Sửa lại urlPatterns cho ngắn gọn và dễ gọi từ Header
@WebServlet(name = "ManagerEmployeeServlet", urlPatterns = {"/manager-employee"})
public class ManagerEmployeeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 1. Gọi DAO để lấy dữ liệu từ CSDL
        EmployeeDAO dao = new EmployeeDAO();
        List<Employee> list = dao.getAllEmployee();

        // 2. Đẩy danh sách vào request với tên "listE" (khớp với c:forEach trong jsp)
        request.setAttribute("listE", list);

        // 3. Chuyển hướng sang trang giao diện quản lý
        request.getRequestDispatcher("admin_employee.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Thường thì quản lý danh sách chỉ dùng doGet để xem, nên ta gọi lại doGet
        doGet(request, response);
    }
}