package controller;

import dao.ProductDAO;
import model.Product;
import model.Category;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import model.Provider;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.io.InputStream;

@WebServlet(name = "ProductServlet", urlPatterns = {"/product-manager"})
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2, // 2MB
    maxFileSize = 1024 * 1024 * 10,      // 10MB
    maxRequestSize = 1024 * 1024 * 50    // 50MB
)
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
                    String keyword = request.getParameter("keyword");
                    List<Product> list;
                    if (keyword != null && !keyword.isEmpty()) {
                        list = dao.searchProducts(keyword);
                    } else {
                        list = dao.getAllProducts();
                    }
                    
                    List<Category> listC = dao.getAllCategories();
                    List<Provider> listS = dao.getAllSuppliers();
                    List<String> listBaseUnits = dao.getBaseUnits();
                    List<String> listLargeUnits = dao.getLargeUnits();
                    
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
                    
                    // 1. XỬ LÝ SỐ
                    try {
                        String rateStr = request.getParameter("conversionRate");
                        p.setConversionRate((rateStr != null && !rateStr.isEmpty()) ? Integer.parseInt(rateStr) : 0);
                        
                        String priceStr = request.getParameter("price");
                        if (priceStr != null && !priceStr.isEmpty()) {
                            p.setPrice(new BigDecimal(priceStr.trim()));
                        } else {
                            p.setPrice(BigDecimal.ZERO);
                        }
                    } catch (Exception e) {
                        p.setConversionRate(0);
                        p.setPrice(BigDecimal.ZERO);
                    }

                    p.setIngredient(request.getParameter("ingredient"));
                    p.setDescription(request.getParameter("description"));
                    p.setUsage(request.getParameter("usage"));

                    // 2. XỬ LÝ TẢI ẢNH (PHẦN QUAN TRỌNG NHẤT)
                    String fileName = "";
                    String oldImage = request.getParameter("oldImageLink"); // Lấy link ảnh cũ từ trường hidden
                    
                    // Lấy file từ input "imageFile" trong JSP
                    Part filePart = request.getPart("imageFile"); 
                    
                    if (filePart != null && filePart.getSize() > 0) {
                        // Lấy tên file an toàn (đã bọc Paths.get để chống lỗi trên một số trình duyệt)
                        fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
                        
                        // Đường dẫn lưu vào thư mục 'img' trong project
                        String uploadPath = getServletContext().getRealPath("/") + "img";
                        File uploadDir = new File(uploadPath);
                        if (!uploadDir.exists()) uploadDir.mkdir();

                        // --- ĐÃ SỬA LỖI TẠI ĐÂY ---
                        // Dùng InputStream và Files.copy thay cho filePart.write() để tránh lỗi đường dẫn GlassFish
                        try (InputStream fileContent = filePart.getInputStream()) {
                            Files.copy(fileContent, Paths.get(uploadPath, fileName), StandardCopyOption.REPLACE_EXISTING);
                        }
                        // --------------------------

                        p.setImage(fileName); // Gán tên file mới cho Product
                    } else {
                        // Người dùng không chọn ảnh mới, dùng lại ảnh cũ
                        p.setImage(oldImage);
                    }


                    // 3. LƯU VÀO DATABASE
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
                
                case "trash":
                    // Lấy danh sách thuốc đã bị xóa (TrangThai = 0)
                    List<Product> deletedList = dao.getDeletedProducts();
                    request.setAttribute("productList", deletedList); 
                    // Chuyển hướng tới giao diện Thùng Rác (bạn cần tạo file jsp này)
                    request.getRequestDispatcher("/admin/admin-product-trash.jsp").forward(request, response);
                    break;

                case "restore":
                    String idRestore = request.getParameter("id");
                    boolean resOk = dao.restoreProduct(idRestore); // Gọi hàm Update TrangThai = 1
                    request.getSession().setAttribute("message", resOk ? "Đã khôi phục thuốc thành công!" : "Lỗi khi khôi phục!");
                    request.getSession().setAttribute("msgType", resOk ? "success" : "danger");
                    // Khôi phục xong thì trả về trang thùng rác
                    response.sendRedirect(request.getContextPath() + "/product-manager?action=trash");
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