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
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "EmployeeServlet", urlPatterns = {"/employee"})
public class EmployeeServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        EmployeeDAO dao = new EmployeeDAO();

        // 1. Hiển thị danh sách nhân viên
        if (action == null || action.equals("list")) {
            List<Employee> list = dao.getAllEmployee();
            request.setAttribute("listE", list);
            request.getRequestDispatcher("admin/admin-employee.jsp").forward(request, response);
        } 
        
        // --- MỚI: 2. Xử lý Tìm kiếm nhân viên ---
        else if (action.equals("search")) {
            String txtSearch = request.getParameter("txtSearch"); // Lấy từ khóa từ thanh search
            List<Employee> list = dao.searchEmployee(txtSearch); // Gọi hàm search từ DAO
            
            request.setAttribute("listE", list);
            request.setAttribute("lastSearch", txtSearch); // Gửi lại từ khóa để hiển thị trên ô input
            request.getRequestDispatcher("admin/admin-employee.jsp").forward(request, response);
        }

        // 3. Mở trang Đăng ký (Thêm mới)
        else if (action.equals("add")) {
            String nextID = dao.getNextEmployeeID();
            request.setAttribute("nextID", nextID);
            request.getRequestDispatcher("admin/register.jsp").forward(request, response);
        }

        // 4. Xử lý lưu nhân viên mới
        else if (action.equals("insert")) {
            String id = request.getParameter("id");
            String name = request.getParameter("fullname");
            String phone = request.getParameter("phone");
            String user = request.getParameter("user");
            String pass = request.getParameter("pass");
            String role = request.getParameter("role");

            if (dao.checkUserExist(user)) {
                request.setAttribute("error", "Tên đăng nhập đã tồn tại!");
                request.setAttribute("nextID", dao.getNextEmployeeID());
                request.getRequestDispatcher("admin/register.jsp").forward(request, response);
            } else {
                dao.registerEmployee(id, name, phone, user, pass, role);
                request.setAttribute("mess", "Đã đăng ký thành công nhân viên: " + name);
                List<Employee> list = dao.getAllEmployee();
                request.setAttribute("listE", list);
                request.getRequestDispatcher("admin/admin-employee.jsp").forward(request, response);
            }
        }

        // 5. Xóa nhân viên 
        else if (action.equals("delete")) {
            String id = request.getParameter("id");
            dao.deleteEmployee(id);
            
            // Nên dùng cách này để hiện thông báo xóa thành công
            request.setAttribute("mess", "Đã xóa nhân viên mã: " + id);
            List<Employee> list = dao.getAllEmployee();
            request.setAttribute("listE", list);
            request.getRequestDispatcher("admin/admin-employee.jsp").forward(request, response);
        }
        
        // 6. Hiển thị trang Sửa thông tin cơ bản
        else if (action.equals("edit")) {
            String id = request.getParameter("id");
            Employee e = dao.getEmployeeByID(id);
            request.setAttribute("emp", e);
            request.getRequestDispatcher("admin/update-employee.jsp").forward(request, response);
        }
        

        // 7. Xử lý Cập nhật thông tin cơ bản
        else if (action.equals("update")) {        
            // Lấy đúng name="employeeId" từ JSP
            String id = request.getParameter("employeeId"); 
            String name = request.getParameter("fullname");
            String phone = request.getParameter("phone");
            String user = request.getParameter("username"); 
            String role = request.getParameter("role");

            // Kiểm tra log console để debug (nếu ra null là do sai tên input ở JSP)
            System.out.println("ID nhận được: " + id);

            // Gọi DAO cập nhật vào CSDL
            dao.updateEmployee(id, name, phone, user, role);

            // Gửi thông báo kèm mã ID
            request.setAttribute("mess", "Cập nhật thành công nhân viên mã: " + id);
            
            // Load lại danh sách và forward về trang quản lý
            List<Employee> list = dao.getAllEmployee();
            request.setAttribute("listE", list);
            request.getRequestDispatcher("admin/admin-employee.jsp").forward(request, response);
        }

        

        // 8. Mở trang Thay đổi mật khẩu
        else if (action.equals("changepass")) {
            request.getRequestDispatcher("admin/changepass.jsp").forward(request, response);
        }

        // 9. Xử lý logic Thay đổi mật khẩu
        else if (action.equals("doChangePass")) {
            handleChangePass(request, response, dao);
        }
    }

    private void handleChangePass(HttpServletRequest request, HttpServletResponse response, EmployeeDAO dao) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Employee currentAcc = (Employee) session.getAttribute("account");
        
        String userTarget = request.getParameter("userTarget"); 
        String oldPass = request.getParameter("oldPass");
        String newPass = request.getParameter("newPass");
        String confirm = request.getParameter("confirmPass");

        if (currentAcc == null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        if (!currentAcc.getPassword().equals(oldPass)) {
            request.setAttribute("error", "Mật khẩu cũ không chính xác!");
        } else if (!newPass.equals(confirm)) {
            request.setAttribute("error", "Mật khẩu xác nhận không khớp!");
        } else {
            boolean success = dao.changePassword(userTarget, newPass);
            if (success) {
                request.setAttribute("mess", "Thay đổi mật khẩu thành công cho: " + userTarget);
                if (userTarget.equals(currentAcc.getUsername())) {
                    currentAcc.setPassword(newPass);
                }
            } else {
                request.setAttribute("error", "Tài khoản không tồn tại!");
            }
        }
        request.getRequestDispatcher("admin/changepass.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}