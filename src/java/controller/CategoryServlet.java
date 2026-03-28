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

@WebServlet(name = "CategoryServlet", urlPatterns = {"/category-manager"}) 
public class CategoryServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if (action == null) action = "list";

        ProductDAO dao = new ProductDAO();
        String contextPath = request.getContextPath();

        try {
            switch (action) {
                case "list":
                    String keyword = request.getParameter("keyword");
                    List<Category> list = (keyword != null && !keyword.isEmpty()) 
                                          ? dao.searchCategoriesByName(keyword) 
                                          : dao.getAllCategories();
                    request.setAttribute("categoryList", list);
                    request.getRequestDispatcher("/admin/admin-category.jsp").forward(request, response);
                    break;

                case "add": {
                    String id = request.getParameter("id");
                    String name = request.getParameter("name");
                    String desc = request.getParameter("description");
                    
                    // SỬA TẠI ĐÂY: Xử lý TiLeLoiNhuan kiểu int
                    int profitMargin = 0;
                    try {
                        String pStr = request.getParameter("profitMargin");
                        if (pStr != null && !pStr.isEmpty()) {
                            profitMargin = Integer.parseInt(pStr); // Chuyển sang số nguyên
                        }
                    } catch (NumberFormatException e) {
                        profitMargin = 0;
                    }
                    
                    // SỬA TẠI ĐÂY: Truyền tham số đúng thứ tự Constructor mới: (id, name, profitMargin, description)
                    dao.insertCategory(new Category(id, name, profitMargin, desc));
                    
                    request.getSession().setAttribute("message", "Thêm thành công!");
                    request.getSession().setAttribute("msgType", "success");
                    response.sendRedirect(contextPath + "/category-manager?action=list");
                    break;
                }

                case "update": {
                    String idUp = request.getParameter("id");
                    String nameUp = request.getParameter("name");
                    String descUp = request.getParameter("description");
                    
                    // SỬA TẠI ĐÂY: Xử lý TiLeLoiNhuan kiểu int
                    int profitUp = 0;
                    try {
                        String pStr = request.getParameter("profitMargin");
                        if (pStr != null && !pStr.isEmpty()) {
                            profitUp = Integer.parseInt(pStr); // Chuyển sang số nguyên
                        }
                    } catch (NumberFormatException e) {
                        profitUp = 0;
                    }
                    
                    // SỬA TẠI ĐÂY: Truyền tham số đúng thứ tự Constructor mới: (id, name, profitMargin, description)
                    dao.updateCategory(new Category(idUp, nameUp, profitUp, descUp));
                    
                    request.getSession().setAttribute("message", "Cập nhật thành công!");
                    request.getSession().setAttribute("msgType", "success");
                    response.sendRedirect(contextPath + "/category-manager?action=list");
                    break;
                }

                case "delete":
                    String idDel = request.getParameter("id");
                    dao.deleteCategory(idDel);
                    request.getSession().setAttribute("message", "Xóa thành công!");
                    request.getSession().setAttribute("msgType", "success");
                    response.sendRedirect(contextPath + "/category-manager?action=list");
                    break;

                default:
                    response.sendRedirect(contextPath + "/category-manager?action=list");
                    break;
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
            response.sendRedirect(contextPath + "/category-manager?action=list");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }
}