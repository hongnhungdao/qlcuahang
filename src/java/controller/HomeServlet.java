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
        
        // --- PHẦN BẢO MẬT: Phải kiểm tra đúng tên "account" ---
        HttpSession session = request.getSession();
        if (session.getAttribute("account") == null) { 
            // SỬA: Đổi "e" thành "account" để khớp với LoginServlet
            response.sendRedirect("login"); 
            return;
        }
        // ------------------------------------------------------------------------------
        
        ProductDAO dao = new ProductDAO();
        
        // 1. Lấy dữ liệu sản phẩm và danh mục từ database
        List<Product> productList = dao.getAllProducts();
        List<Category> categoryList = dao.getAllCategories();
        
        // 2. Đẩy dữ liệu sang trang home.jsp
        request.setAttribute("productList", productList);
        request.setAttribute("categoryList", categoryList);
        
        request.getRequestDispatcher("/home.jsp").forward(request, response);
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