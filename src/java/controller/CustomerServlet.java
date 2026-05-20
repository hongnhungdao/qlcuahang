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

        if ("getNameByPhone".equals(action)) {
            String phone = request.getParameter("phone");
            String name = customerDAO.getCustomerNameByPhone(phone);

            response.setContentType("text/plain;charset=UTF-8");
            response.setCharacterEncoding("UTF-8"); 
            
            if (name != null) {
                response.getWriter().write(name);
            } else {
                response.getWriter().write("");
            }
            return; 
        }

        if ("delete".equals(action)) {
            String id = request.getParameter("id");
            if (id != null && !id.isEmpty()) {
                customerDAO.delete(id);
            }
            response.sendRedirect(request.getContextPath() + "/admin/customers?view=edit");
            return;
        }if ("checkPhone".equals(action)) {
            String phone = request.getParameter("phone");
            boolean exists = customerDAO.isPhoneExists(phone);

            response.setContentType("text/plain");
            response.getWriter().write(String.valueOf(exists));
            return; 
        }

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
        request.setCharacterEncoding("UTF-8");
        CustomerDAO customerDAO = new CustomerDAO();
        
        // Lấy dữ liệu từ form 
        String customerId = request.getParameter("customerId"); 
        String fullName = request.getParameter("fullName");    
        String phone = request.getParameter("phone");           
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            if (customerDAO.isPhoneExists(phone)) {
                request.getSession().setAttribute("errorMessage", "Số điện thoại " + phone + " đã tồn tại!");
                response.sendRedirect(request.getContextPath() + "/admin/customers?view=edit");
                return; 
            }

            customerDAO.insertCustomer(customerId, fullName, phone);
            request.getSession().setAttribute("successMessage", "Thêm khách hàng thành công!");
        } else if ("update".equals(action)) {
            Customer c = new Customer();
            c.setCustomerId(customerId);
            c.setFullName(fullName);
            c.setPhone(phone);
            
            customerDAO.update(c); 
        }
        
        response.sendRedirect(request.getContextPath() + "/admin/customers?view=edit");
    }
}