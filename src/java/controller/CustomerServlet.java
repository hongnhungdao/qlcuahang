
package controller;

import dao.CustomerDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Customer;
import java.time.LocalDate;

@WebServlet("/admin/customers")
public class CustomerServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        CustomerDAO dao = new CustomerDAO();
        String action = request.getParameter("action");

        // --- 1. XỬ LÝ AJAX LẤY TÊN KHÁCH HÀNG ---
        if ("getNameByPhone".equals(action)) {
            String phone = request.getParameter("phone");
            String name = dao.getCustomerNameByPhone(phone);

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

        // --- 2. XỬ LÝ XÓA ---
        if ("delete".equals(action)) {
            String id = request.getParameter("id");
            if (id != null && !id.isEmpty()) {
                dao.delete(id);
            }
            // Quay lại view=edit để tiếp tục quản lý
            response.sendRedirect(request.getContextPath() + "/admin/customers?view=edit");
            return;
        }

        // --- 3. CHUẨN BỊ DỮ LIỆU HIỂN THỊ ---
        String view = request.getParameter("view");
        request.setAttribute("customers", dao.getAll());
        request.setAttribute("nextMaKH", dao.generateNewMaKH());
        request.setAttribute("isEditMode", "edit".equals(view));

        // QUAN TRỌNG: Sửa đường dẫn forward vào thư mục /employee/
        request.getRequestDispatcher("/employee/customer-list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Đảm bảo nhận dữ liệu tiếng Việt từ Form
        request.setCharacterEncoding("UTF-8");
        CustomerDAO dao = new CustomerDAO();
        
        String ma = request.getParameter("maKH");
        String ten = request.getParameter("hoTen");
        String sdt = request.getParameter("sdt");
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            dao.insertCustomer(ma, ten, sdt);
        } else if ("update".equals(action)) {
            Customer c = new Customer();
            c.setCustomerId(ma);
            c.setFullName(ten);
            c.setPhone(sdt);
            // Bạn nên bổ sung hàm update(Customer c) trong CustomerDAO để nhận object
            dao.update(c); 
        }
        
        // Sau khi Thêm/Sửa, tự động quay lại trang quản lý (view=edit)
        response.sendRedirect(request.getContextPath() + "/admin/customers?view=edit");
    }
}