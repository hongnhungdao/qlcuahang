////package controller;
////
////import dao.ProductDAO;
////import model.Category;
////import java.io.IOException;
////import java.util.List;
////import jakarta.servlet.ServletException;
////import jakarta.servlet.annotation.WebServlet;
////import jakarta.servlet.http.HttpServlet;
////import jakarta.servlet.http.HttpServletRequest;
////import jakarta.servlet.http.HttpServletResponse;
////
////@WebServlet(name = "CategoryServlet", urlPatterns = {"/category-manager"}) 
////public class CategoryServlet extends HttpServlet {
////
////    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
////            throws ServletException, IOException {
////        response.setContentType("text/html;charset=UTF-8");
////        request.setCharacterEncoding("UTF-8");
////
////        String action = request.getParameter("action");
////        if (action == null) action = "list";
////
////        ProductDAO dao = new ProductDAO();
////        String contextPath = request.getContextPath();
////
////        try {
////            switch (action) {
////                case "list":
////                    String keyword = request.getParameter("keyword");
////                    List<Category> list = (keyword != null && !keyword.isEmpty()) 
////                                          ? dao.searchCategoriesByName(keyword) 
////                                          : dao.getAllCategories();
////                    request.setAttribute("categoryList", list);
////                    request.getRequestDispatcher("/admin/admin-category.jsp").forward(request, response);
////                    break;
////
////                case "add":
////                    String id = request.getParameter("id");
////                    String name = request.getParameter("name");
////                    String desc = request.getParameter("description");
////                    dao.insertCategory(new Category(id, name, desc));
////                    request.getSession().setAttribute("message", "Thêm thành công!");
////                    request.getSession().setAttribute("msgType", "success");
////                    response.sendRedirect(contextPath + "/category-manager?action=list");
////                    break;
////
////                case "delete":
////                    String idDel = request.getParameter("id");
////                    dao.deleteCategory(idDel);
////                    request.getSession().setAttribute("message", "Xóa thành công!");
////                    request.getSession().setAttribute("msgType", "success");
////                    response.sendRedirect(contextPath + "/category-manager?action=list");
////                    break;
////                
////                case "update":
////                    String idUp = request.getParameter("id");
////                    String nameUp = request.getParameter("name");
////                    String descUp = request.getParameter("description");
////                    dao.updateCategory(new Category(idUp, nameUp, descUp));
////                    request.getSession().setAttribute("message", "Cập nhật thành công!");
////                    request.getSession().setAttribute("msgType", "success");
////                    response.sendRedirect(contextPath + "/category-manager?action=list");
////                    break;
////
////                default:
////                    response.sendRedirect(contextPath + "/category-manager?action=list");
////                    break;
////            }
////        } catch (Exception e) { e.printStackTrace(); }
////    }
////
////    @Override
////    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
////        processRequest(request, response);
////    }
////
////    @Override
////    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
////        processRequest(request, response);
////    }
////}
//
//
//package controller;
//
//import dao.ProductDAO;
//import model.Category;
//import java.io.IOException;
//import java.math.BigDecimal;
//import java.util.List;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//
//@WebServlet(name = "CategoryServlet", urlPatterns = {"/category-manager"}) 
//public class CategoryServlet extends HttpServlet {
//
//    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        response.setContentType("text/html;charset=UTF-8");
//        request.setCharacterEncoding("UTF-8");
//
//        String action = request.getParameter("action");
//        if (action == null) action = "list";
//
//        ProductDAO dao = new ProductDAO();
//        String contextPath = request.getContextPath();
//
//        try {
//            switch (action) {
//                case "list":
//                    String keyword = request.getParameter("keyword");
//                    List<Category> list = (keyword != null && !keyword.isEmpty()) 
//                                          ? dao.searchCategoriesByName(keyword) 
//                                          : dao.getAllCategories();
//                    request.setAttribute("categoryList", list);
//                    request.getRequestDispatcher("/admin/admin-category.jsp").forward(request, response);
//                    break;
//
//                case "add":
//                    String id = request.getParameter("id");
//                    String name = request.getParameter("name");
//                    String desc = request.getParameter("description");
//                    
//                    // Lấy thêm tỉ lệ lợi nhuận từ form
//                    double profitMargin = 0;
//                    try {
//                        profitMargin = Double.parseDouble(request.getParameter("profitMargin"));
//                    } catch (Exception e) { profitMargin = 0; }
//                    
//                    // Cập nhật Constructor của Category (Nhung nhớ sửa file model Category tương ứng nhé)
//                    dao.insertCategory(new Category(id, name, desc, profitMargin));
//                    
//                    request.getSession().setAttribute("message", "Thêm thành công!");
//                    request.getSession().setAttribute("msgType", "success");
//                    response.sendRedirect(contextPath + "/category-manager?action=list");
//                    break;
//
//                case "update":
//                    String idUp = request.getParameter("id");
//                    String nameUp = request.getParameter("name");
//                    String descUp = request.getParameter("description");
//                    
//                    // Lấy tỉ lệ lợi nhuận mới khi cập nhật
//                    double profitUp = 0;
//                    try {
//                        profitUp = Double.parseDouble(request.getParameter("profitMargin"));
//                    } catch (Exception e) { profitUp = 0; }
//                    
//                    dao.updateCategory(new Category(idUp, nameUp, descUp, profitUp));
//                    
//                    request.getSession().setAttribute("message", "Cập nhật thành công!");
//                    request.getSession().setAttribute("msgType", "success");
//                    response.sendRedirect(contextPath + "/category-manager?action=list");
//                    break;
//
//                case "delete":
//                    String idDel = request.getParameter("id");
//                    dao.deleteCategory(idDel);
//                    request.getSession().setAttribute("message", "Xóa thành công!");
//                    request.getSession().setAttribute("msgType", "success");
//                    response.sendRedirect(contextPath + "/category-manager?action=list");
//                    break;
//
//                default:
//                    response.sendRedirect(contextPath + "/category-manager?action=list");
//                    break;
//            }
//        } catch (Exception e) { 
//            e.printStackTrace(); 
//            response.sendRedirect(contextPath + "/category-manager?action=list");
//        }
//    }
//
//    @Override
//    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//        processRequest(request, response);
//    }
//
//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//        processRequest(request, response);
//    }
//}

package controller;

import dao.ProductDAO;
import model.Category;
import java.io.IOException;
import java.math.BigDecimal; // Import quan trọng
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
                    
                    // Xử lý trực tiếp BigDecimal
                    BigDecimal profitMargin = BigDecimal.ZERO;
                    try {
                        String pStr = request.getParameter("profitMargin");
                        if (pStr != null && !pStr.isEmpty()) {
                            profitMargin = new BigDecimal(pStr);
                        }
                    } catch (NumberFormatException e) {
                        profitMargin = BigDecimal.ZERO;
                    }
                    
                    // Truyền trực tiếp vào Constructor của Category
                    dao.insertCategory(new Category(id, name, desc, profitMargin));
                    
                    request.getSession().setAttribute("message", "Thêm thành công!");
                    request.getSession().setAttribute("msgType", "success");
                    response.sendRedirect(contextPath + "/category-manager?action=list");
                    break;
                }

                case "update": {
                    String idUp = request.getParameter("id");
                    String nameUp = request.getParameter("name");
                    String descUp = request.getParameter("description");
                    
                    // Xử lý trực tiếp BigDecimal
                    BigDecimal profitUp = BigDecimal.ZERO;
                    try {
                        String pStr = request.getParameter("profitMargin");
                        if (pStr != null && !pStr.isEmpty()) {
                            profitUp = new BigDecimal(pStr);
                        }
                    } catch (NumberFormatException e) {
                        profitUp = BigDecimal.ZERO;
                    }
                    
                    // Truyền trực tiếp vào Constructor của Category
                    dao.updateCategory(new Category(idUp, nameUp, descUp, profitUp));
                    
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