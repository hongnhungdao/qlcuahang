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
        
        request.setCharacterEncoding("UTF-8");
        CustomerDAO customerDAO = new CustomerDAO();
        String action = request.getParameter("action");
        String keyword = request.getParameter("txtSearch");

        // --- 1. XỬ LÝ AJAX LẤY TÊN KHÁCH HÀNG 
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
            return; 
        }

        // --- 2. XỬ LÝ XÓA (
        if ("delete".equals(action)) {
            String id = request.getParameter("id");
            if (id != null && !id.isEmpty()) {
                customerDAO.delete(id);
            }
            // Quay lại view=edit để tiếp tục quản lý
            response.sendRedirect(request.getContextPath() + "/admin/customers?view=edit");
            return;
        }if ("checkPhone".equals(action)) {
            String phone = request.getParameter("phone");
            boolean exists = customerDAO.isPhoneExists(phone);

            response.setContentType("text/plain");
            response.getWriter().write(String.valueOf(exists));
            return; // Dừng xử lý tại đây
        }

        // --- 3. CHUẨN BỊ DỮ LIỆU HIỂN THỊ 
        String view = request.getParameter("view");
        List<Customer> list;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
                list = customerDAO.searchCustomer(keyword.trim());
                request.setAttribute("txtSearch", keyword); // Gửi lại để hiển thị trên ô input
            } else {
                list = customerDAO.getAll();
            }

            request.setAttribute("customers", list);
            request.setAttribute("nextCustomerId", customerDAO.generateNewMaKH());
            request.setAttribute("isEditMode", "edit".equals(view));

            request.getRequestDispatcher("/employee/customer-list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Đảm bảo nhận dữ liệu tiếng Việt từ Form
        request.setCharacterEncoding("UTF-8");
        CustomerDAO customerDAO = new CustomerDAO();
        
        // Lấy dữ liệu từ form 
        String customerId = request.getParameter("customerId"); 
        String fullName = request.getParameter("fullName");    
        String phone = request.getParameter("phone");           
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            // 1. Kiểm tra xem số điện thoại đã tồn tại chưa
            if (customerDAO.isPhoneExists(phone)) {
                // 2. Nếu đã tồn tại, gửi thông báo lỗi và không lưu
                request.getSession().setAttribute("errorMessage", "Số điện thoại " + phone + " đã tồn tại!");
                response.sendRedirect(request.getContextPath() + "/admin/customers?view=edit");
                return; // Dừng hàm tại đây, không chạy xuống lệnh insert bên dưới
            }

            // 3. Nếu chưa tồn tại thì mới tiến hành thêm mới
            customerDAO.insertCustomer(customerId, fullName, phone);
            request.getSession().setAttribute("successMessage", "Thêm khách hàng thành công!");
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