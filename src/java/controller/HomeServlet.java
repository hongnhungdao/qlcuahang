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

@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        ProductDAO dao = new ProductDAO();
        
        // 1. Lấy dữ liệu từ DAO
        List<Product> productList = dao.getAllProducts();
        List<Category> categoryList = dao.getAllCategories();
        System.out.println(">>> DEBUG: So luong san pham lay duoc: " + (productList != null ? productList.size() : "NULL"));
        System.out.println(">>> DEBUG: So luong danh muc lay duoc: " + (categoryList != null ? categoryList.size() : "NULL"));
        
        // 2. Đẩy dữ liệu sang trang JSP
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