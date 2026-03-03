package controller;

import dao.ProductDAO;
import model.Product;
import model.Category;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        
        // 1. Kiểm tra đăng nhập
        HttpSession session = request.getSession();
        if (session.getAttribute("account") == null) { 
            response.sendRedirect(request.getContextPath() + "/auth?action=login"); 
            return;
        }
        
        // 2. Lấy tham số bộ lọc từ Request
        String categoryId = request.getParameter("cid"); 
        String priceRange = request.getParameter("price"); 
        
        // Xử lý giá trị mặc định để tránh lỗi SQL khi lần đầu load trang
        if (categoryId == null || categoryId.isEmpty()) {
            categoryId = "0";
        }
        if (priceRange == null || priceRange.isEmpty()) {
            priceRange = "0";
        }
        
        ProductDAO dao = new ProductDAO();

        try {
            // 3. Lấy dữ liệu từ DAO
            // listP: Danh sách thuốc thỏa mãn bộ lọc
            List<Product> productList = dao.getFilteredProducts(categoryId, priceRange);

            // listC: Toàn bộ danh mục để đổ vào Select Box ở bộ lọc
            List<Category> categoryList = dao.getAllCategories();
            
            // 4. Gửi dữ liệu sang JSP
            request.setAttribute("listP", productList);  
            request.setAttribute("listC", categoryList); 
            
            // 5. Gửi lại trạng thái để giữ dấu (selected) trên giao diện
            request.setAttribute("selectedCid", categoryId);
            request.setAttribute("selectedPrice", priceRange);
            
            // 6. Chuyển hướng sang giao diện home.jsp
            request.getRequestDispatcher("home.jsp").forward(request, response);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Lỗi hệ thống: " + e.getMessage());
        }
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