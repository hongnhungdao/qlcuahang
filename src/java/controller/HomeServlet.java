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

        // --- BỔ SUNG: Xử lý xem chi tiết sản phẩm ---
        String action = request.getParameter("action");
        if ("detail".equals(action)) {
            String id = request.getParameter("id");
            if (id != null) {
                ProductDAO dao = new ProductDAO();
                Product p = dao.getProductByID(id); // Gọi hàm lấy 1 sản phẩm
                if (p != null) {
                    // Trong HomeServlet.java
            request.setAttribute("p", p); // Sửa "detail" thành "p" cho khớp với file JSP của bạn
            request.getRequestDispatcher("admin/product-detail.jsp").forward(request, response);
                    return; // Thoát để không chạy tiếp logic danh sách bên dưới
                }
            }
        }
        // --- KẾT THÚC PHẦN BỔ SUNG ---
        
        // 2. Lấy tham số từ Request (Giữ nguyên các hàm chức năng khác)
        String keyword = request.getParameter("keyword"); 
        String categoryId = request.getParameter("cid"); 
        String priceRange = request.getParameter("price"); 
        
        // Xử lý giá trị mặc định
        if (categoryId == null || categoryId.isEmpty()) categoryId = "0";
        if (priceRange == null || priceRange.isEmpty()) priceRange = "0";
        
        ProductDAO dao = new ProductDAO();

        try {
            List<Product> productList;

            // 3. Logic xử lý: Ưu tiên tìm kiếm theo từ khóa trước
            if (keyword != null && !keyword.trim().isEmpty()) {
                productList = dao.searchProducts(keyword);
            } else {
                productList = dao.getFilteredProducts(categoryId, priceRange);
            }

            // Lấy toàn bộ danh mục cho bộ lọc sidebar/header
            List<Category> categoryList = dao.getAllCategories();
            
            // 4. Gửi dữ liệu sang JSP
            request.setAttribute("listP", productList);  
            request.setAttribute("listC", categoryList); 
            
            // 5. Gửi lại trạng thái để giữ giao diện
            request.setAttribute("selectedCid", categoryId);
            request.setAttribute("selectedPrice", priceRange);
            request.setAttribute("lastKeyword", keyword); 
            
            request.getRequestDispatcher("home.jsp").forward(request, response);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("home.jsp");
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