package controller;

import dao.ProductDAO;
import model.Category;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "CategoryServlet", urlPatterns = {"/admin/categories"})
public class CategoryServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8"); // Đảm bảo không lỗi font tiếng Việt khi thêm

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        ProductDAO dao = new ProductDAO();

        try {
            switch (action) {
                case "list":
                    String keyword = request.getParameter("keyword");
                    List<Category> list;
                    if (keyword != null && !keyword.isEmpty()) {
                        list = dao.searchCategoriesByName(keyword);
                    } else {
                        list = dao.getAllCategories();
                    }
                    request.setAttribute("categoryList", list);
                    request.getRequestDispatcher("/admin/admin-category.jsp").forward(request, response);
                    break;

                case "add":
                    String id = request.getParameter("id");
                    String name = request.getParameter("name");
                    String description = request.getParameter("description");

                    Category newCat = new Category(id, name, description);
                    boolean isAdded = dao.insertCategory(newCat); 

                    if (isAdded) {
                        // Gửi thông báo thành công vào session
                        request.getSession().setAttribute("message", "Thêm danh mục mới thành công!");
                        request.getSession().setAttribute("msgType", "success");
                    } else {
                        request.getSession().setAttribute("message", "Có lỗi xảy ra, vui lòng thử lại!");
                        request.getSession().setAttribute("msgType", "danger");
                    }

                    response.sendRedirect("categories?action=list");
                    break;

                case "delete":
                    String idDelete = request.getParameter("id");
                    boolean isDeleted = dao.deleteCategory(idDelete);

                    if (isDeleted) {
                        request.getSession().setAttribute("message", "Xóa danh mục thành công!");
                        request.getSession().setAttribute("msgType", "success");
                    } else {
                        request.getSession().setAttribute("message", "Không thể xóa danh mục này (có thể đang chứa thuốc)!");
                        request.getSession().setAttribute("msgType", "danger");
                    }
                    response.sendRedirect("categories?action=list");
                    break;
                    
                 case "update":
                    String idUpdate = request.getParameter("id");
                    String nameUpdate = request.getParameter("name");
                    String descUpdate = request.getParameter("description");

                    Category catUpdate = new Category(idUpdate, nameUpdate, descUpdate);
                    boolean isUpdated = dao.updateCategory(catUpdate);

                    if (isUpdated) {
                        request.getSession().setAttribute("message", "Cập nhật danh mục thành công!");
                        request.getSession().setAttribute("msgType", "success");
                    } else {
                        request.getSession().setAttribute("message", "Cập nhật thất bại!");
                        request.getSession().setAttribute("msgType", "danger");
                    }
                    response.sendRedirect("categories?action=list");
                    break;

                default:
                    response.sendRedirect("categories?action=list");
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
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