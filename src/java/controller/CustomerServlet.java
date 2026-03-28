package controller;

import dao.CustomerDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Customer;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/admin/customers")
public class CustomerServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        CustomerDAO customerDAO = new CustomerDAO();
        String action = request.getParameter("action");

        // --- 1. XỬ LÝ AJAX LẤY TÊN KHÁCH HÀNG (Logic giữ nguyên) ---
        if ("getNameByPhone".equals(action)) {
            String phone = request.getParameter("phone");
            String name = customerDAO.getCustomerNameByPhone(phone);

            // Thiết lập encoding để không lỗi font tiếng Việt khi trả về AJAX
            response.setContentType("text/plain;charset=UTF-8");
            response.setCharacterEncoding("UTF-8"); 
            
            if (name != null) {
                response.getWriter().write(name);
            } else {
                response.getWriter().write("");
            }
            return; // Dừng tại đây, không chạy xuống phần forward JSP
        }

        // --- 2. XỬ LÝ XÓA (Logic giữ nguyên) ---
        if ("delete".equals(action)) {
            String id = request.getParameter("id");
            if (id != null && !id.isEmpty()) {
                customerDAO.delete(id);
            }
            // Quay lại view=edit để tiếp tục quản lý
            response.sendRedirect(request.getContextPath() + "/admin/customers?view=edit");
            return;
        }

        // --- 3. CHUẨN BỊ DỮ LIỆU HIỂN THỊ (Logic giữ nguyên) ---
        String view = request.getParameter("view");
        
        // Anh hóa tên Attribute để dùng trong JSP
        request.setAttribute("customers", customerDAO.getAll());
        request.setAttribute("nextCustomerId", customerDAO.generateNewMaKH()); // Đổi ma -> Id
        request.setAttribute("isEditMode", "edit".equals(view));

        // Forward vào thư mục /employee/ theo đúng file gốc của bạn
        request.getRequestDispatcher("/employee/customer-list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Đảm bảo nhận dữ liệu tiếng Việt từ Form
        request.setCharacterEncoding("UTF-8");
        CustomerDAO customerDAO = new CustomerDAO();
        
        // Lấy dữ liệu từ form (Sửa tên parameter cho khớp với JSP nếu bạn đã đổi bên JSP)
        String customerId = request.getParameter("customerId"); // gốc là maKH
        String fullName = request.getParameter("fullName");     // gốc là hoTen
        String phone = request.getParameter("phone");           // gốc là sdt
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            // Giữ nguyên logic gọi hàm insert
            customerDAO.insertCustomer(customerId, fullName, phone);
        } else if ("update".equals(action)) {
            // Logic tạo Object Customer và gọi hàm update
            Customer c = new Customer();
            c.setCustomerId(customerId);
            c.setFullName(fullName);
            c.setPhone(phone);
            
            customerDAO.update(c); 
        }
        
        // Sau khi Thêm/Sửa, tự động quay lại trang quản lý (view=edit)
        response.sendRedirect(request.getContextPath() + "/admin/customers?view=edit");
    }
}