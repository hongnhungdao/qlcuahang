package controller;

import dao.ProductDAO;
import model.Product;
import model.Category;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ProductServlet", urlPatterns = {"/product-manager"})
public class ProductServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }
        ProductDAO dao = new ProductDAO();

        try {
            switch (action) {
                case "list":
                    // 1. Xử lý tìm kiếm
                    String keyword = request.getParameter("keyword");
                    List<Product> list;
                    if (keyword != null && !keyword.isEmpty()) {
                        list = dao.searchProducts(keyword);
                    } else {
                        list = dao.getAllProducts();
                    }
                    
                    // 2. Lấy dữ liệu cho các Dropdown riêng biệt
                    List<Category> listC = dao.getAllCategories();
                    List<String> listS = dao.getAllSuppliers();      // Danh sách Nhà cung cấp
                    List<String> listBaseUnits = dao.getBaseUnits();   // Chỉ lấy từ cột DonViCoBan
                    List<String> listLargeUnits = dao.getLargeUnits(); // Chỉ lấy từ cột DonViLon
                    
                    // 3. Đẩy dữ liệu sang JSP
                    request.setAttribute("productList", list);
                    request.setAttribute("listC", listC);
                    request.setAttribute("listS", listS);
                    request.setAttribute("listBaseUnits", listBaseUnits);
                    request.setAttribute("listLargeUnits", listLargeUnits);
                    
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
                    
                    // Xử lý số: Đơn giá & Tỷ lệ quy đổi
                    try {
                        String rateStr = request.getParameter("conversionRate");
                        p.setConversionRate((rateStr != null && !rateStr.isEmpty()) ? Integer.parseInt(rateStr) : 0);
                        
                        String priceStr = request.getParameter("price");
                        if (priceStr != null && !priceStr.isEmpty()) {
                            // Chuyển đổi sang BigDecimal, xóa bớt khoảng trắng nếu có
                            p.setPrice(new BigDecimal(priceStr.trim()));
                        } else {
                            p.setPrice(BigDecimal.ZERO);
                        }
                    } catch (Exception e) {
                        p.setConversionRate(0);
                        p.setPrice(BigDecimal.ZERO);
                        System.err.println("Lỗi chuyển đổi số tại ProductServlet: " + e.getMessage());
                    }

                    // Tách riêng Thành phần và Mô tả
                    p.setIngredient(request.getParameter("ingredient"));
                    p.setDescription(request.getParameter("description"));
                    
                    p.setUsage(request.getParameter("usage"));
                    p.setImage(request.getParameter("image"));

                    boolean ok;
                    if ("add".equals(action)) {
                        ok = dao.insertProduct(p);
                    } else {
                        ok = dao.updateProduct(p);
                    }
                    
                    request.getSession().setAttribute("message", ok ? "Thao tác thành công!" : "Lỗi: Không thể lưu sản phẩm!");
                    request.getSession().setAttribute("msgType", ok ? "success" : "danger");
                    
                    response.sendRedirect(request.getContextPath() + "/product-manager?action=list");
                    break;

                case "delete":
                    String idDelete = request.getParameter("id");
                    boolean delOk = dao.deleteProduct(idDelete);
                    
                    request.getSession().setAttribute("message", delOk ? "Đã xóa sản phẩm!" : "Lỗi khi xóa sản phẩm!");
                    request.getSession().setAttribute("msgType", delOk ? "success" : "warning");
                    
                    response.sendRedirect(request.getContextPath() + "/product-manager?action=list");
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/product-manager?action=list");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException { 
        processRequest(req, resp); 
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException { 
        processRequest(req, resp); 
    }
}