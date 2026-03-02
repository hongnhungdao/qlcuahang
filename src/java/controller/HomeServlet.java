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
        
        HttpSession session = request.getSession();
        if (session.getAttribute("account") == null) { 
            response.sendRedirect("auth?action=login"); 
            return;
        }
        
        // 1. Lấy đồng thời cả hai giá trị bộ lọc từ Request
        String priceRange = request.getParameter("priceRange");
        String categoryId = request.getParameter("cid"); 
        
        ProductDAO dao = new ProductDAO();

        // 2. Sử dụng hàm lọc kép để lấy sản phẩm thỏa mãn CẢ HAI điều kiện
        // Nếu chọn danh mục GAN và giá dưới 100k, kết quả sẽ trả về đúng sản phẩm giao thoa
        List<Product> productList = dao.getProductsByFilter(categoryId, priceRange);

        // 3. Luôn lấy danh sách danh mục để hiển thị ở menu bên trái
        List<Category> categoryList = dao.getAllCategories();
        
        // 4. Gửi dữ liệu và trạng thái hiện tại về JSP để giữ màu sắc nút bấm
        request.setAttribute("productList", productList);
        request.setAttribute("categoryList", categoryList);
        request.setAttribute("activeCID", categoryId); // Giữ trạng thái danh mục đang chọn
        request.setAttribute("activePrice", priceRange); // Giữ trạng thái khoảng giá đang chọn
        
        request.getRequestDispatcher("home.jsp").forward(request, response);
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