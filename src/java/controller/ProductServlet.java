package controller;

import dao.ProductDAO;
import model.Product;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ProductServlet", urlPatterns = {"/admin/products"})
public class ProductServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if (action == null) action = "list";
        ProductDAO dao = new ProductDAO();

        try {
            switch (action) {
                case "list":
                    String keyword = request.getParameter("keyword");
                    List<Product> list = (keyword != null && !keyword.isEmpty()) 
                        ? dao.getProductsByFilter(keyword, null) : dao.getAllProducts();
                    request.setAttribute("productList", list);
                    // DÙNG FORWARD ĐỂ HIỆN TRANG (Tránh Redirect Loop)
                    request.getRequestDispatcher("/admin/admin-product.jsp").forward(request, response);
                    break;

                case "add":
                case "update":
                    Product p = new Product();
                    p.setId(request.getParameter("id"));
                    p.setCategoryId(request.getParameter("categoryId"));
                    p.setSupplierId(request.getParameter("supplierId"));
                    p.setName(request.getParameter("name"));
                    p.setBaseUnit(request.getParameter("baseUnit"));
                    p.setUnit(request.getParameter("unit"));
                    
                    // Parse số an toàn
                    String rate = request.getParameter("conversionRate");
                    p.setConversionRate((rate != null && !rate.isEmpty()) ? Integer.parseInt(rate) : 0);
                    String price = request.getParameter("price");
                    p.setPrice((price != null && !price.isEmpty()) ? Double.parseDouble(price) : 0.0);

                    p.setDescription(request.getParameter("description"));
                    p.setUsage(request.getParameter("usage"));
                    p.setIngredient(request.getParameter("ingredient"));
                    p.setImage(request.getParameter("image"));

                    boolean ok = "add".equals(action) ? dao.insertProduct(p) : dao.updateProduct(p);
                    
                    // Lưu thông báo vào Session để Redirect không bị mất
                    request.getSession().setAttribute("message", ok ? "Thao tác thành công!" : "Lỗi: Không thể lưu!");
                    request.getSession().setAttribute("msgType", ok ? "success" : "danger");
                    
                    // REDIRECT dứt điểm hành động
                    response.sendRedirect(request.getContextPath() + "/admin/products?action=list");
                    break;

                case "delete":
                    dao.deleteProduct(request.getParameter("id"));
                    response.sendRedirect(request.getContextPath() + "/admin/products?action=list");
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/products?action=list");
        }
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { processRequest(req, resp); }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { processRequest(req, resp); }
}