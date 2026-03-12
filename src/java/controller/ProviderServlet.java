package controller;

import dao.ProviderDAO;
import dao.ImportDAO;
import dao.ProductDAO;
import model.Provider;
import model.Product;
import model.ImportDetail;
import model.Import;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ProviderServlet")
public class ProviderServlet extends HttpServlet {
    private final ProviderDAO providerDAO = new ProviderDAO();
    private final ImportDAO importDAO = new ImportDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "history":
                
                // Lấy lịch sử nhập kho
                request.setAttribute("importHistory", importDAO.getAllImports());
                request.getRequestDispatcher("/import/list-import-stock.jsp").forward(request, response);
                break;

            case "viewDetail":
                // Xem chi tiết một phiếu nhập (Giữ nguyên logic quan trọng của bạn)
                String id = request.getParameter("id");
                Import importMaster = importDAO.getImportById(id);
                List<ImportDetail> details = importDAO.getDetailsByImportId(id);
                
                request.setAttribute("importMaster", importMaster);
                request.setAttribute("importDetails", details);
                request.getRequestDispatcher("/import/view-import-detail.jsp").forward(request, response);
                break;

            case "prepareImport":
                // Chuẩn bị dữ liệu cho trang tạo phiếu nhập mới
                request.setAttribute("providers", providerDAO.getAllProviders(""));
                // Lấy danh sách thuốc (Dùng getSimpleList hoặc getAllProducts tùy DAO của bạn)
                request.setAttribute("products", productDAO.getAllProducts()); 
                request.getRequestDispatcher("/import/import-stock.jsp").forward(request, response);
                break;

            case "delete":
                // Xóa nhà cung cấp
                providerDAO.delete(request.getParameter("id"));
                response.sendRedirect("ProviderServlet?action=list");
                break;
            case "listImport": // Cả 2 action này đều dùng chung 1 logic hiển thị/lọc
                listImport(request, response);
                break;  

            case "list":
            default:
                // Tìm kiếm và hiển thị danh sách nhà cung cấp
                String search = request.getParameter("search");
                request.setAttribute("providers", providerDAO.getAllProviders(search));
                request.getRequestDispatcher("/import/provider-management.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        String action = request.getParameter("action");

        if ("saveImport".equals(action)) {
            // XỬ LÝ LƯU PHIẾU NHẬP (DỮ LIỆU JSON)
            try {
                String importId = request.getParameter("importId");
                String providerId = request.getParameter("finalMaNCC");
                String jsonData = request.getParameter("importListData");

                if (jsonData != null && !jsonData.isEmpty()) {
                    // Định dạng ngày tháng để khớp với Model ImportDetail
                    Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd").create();
                    Type listType = new TypeToken<ArrayList<ImportDetail>>(){}.getType();
                    List<ImportDetail> details = gson.fromJson(jsonData, listType);

                    double totalAmount = 0;
                    for (ImportDetail d : details) {
                        totalAmount += d.getTotalPrice();
                    }

                    // Gọi DAO lưu vào database (Hàm này xử lý Transaction bên trong)
                    boolean success = importDAO.saveImport(importId, providerId, totalAmount, details);
                    
                    if (success) {
                        response.sendRedirect("ProviderServlet?action=history");
                    } else {
                        response.sendRedirect("ProviderServlet?action=prepareImport&status=error");
                    }
                }
            } catch (Exception e) { 
                e.printStackTrace(); 
                response.sendRedirect("ProviderServlet?action=prepareImport&status=exception");
            }

        } else if ("add".equals(action)) {
            // Thêm mới nhà cung cấp
            Provider p = new Provider(
                request.getParameter("id"), request.getParameter("name"),
                request.getParameter("address"), request.getParameter("phone"),
                request.getParameter("email")
            );
            providerDAO.insert(p);
            response.sendRedirect("ProviderServlet?action=list");

        } else if ("update".equals(action)) {
            // Cập nhật nhà cung cấp
            Provider p = new Provider(
                request.getParameter("id"), request.getParameter("name"),
                request.getParameter("address"), request.getParameter("phone"),
                request.getParameter("email")
            );
            providerDAO.update(p);
            response.sendRedirect("ProviderServlet?action=list");
        }
    }
    
    private void listImport(HttpServletRequest request, HttpServletResponse response) 
        throws ServletException, IOException {
    
        String fromDate = request.getParameter("fromDate");
        String toDate = request.getParameter("toDate");
        List<Import> list;

        // Kiểm tra nếu có tham số ngày tháng thì gọi hàm lọc, ngược lại lấy tất cả
        if (fromDate != null && !fromDate.isEmpty() && toDate != null && !toDate.isEmpty()) {
            // Bạn cần đảm bảo ImportDAO đã có hàm getImportsByDate
            list = importDAO.getImportsByDate(fromDate, toDate);
        } else {
            list = importDAO.getAllImports();
        }

        request.setAttribute("importHistory", list);
        // Forward về đúng trang danh sách nhập kho
        request.getRequestDispatcher("/import/list-import-stock.jsp").forward(request, response);
    }
}