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
    private ProviderDAO providerDAO = new ProviderDAO();
    private ImportDAO importDAO = new ImportDAO();
    private ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "history":
                request.setAttribute("importHistory", importDAO.getAllImports());
                request.getRequestDispatcher("/import/list-import-stock.jsp").forward(request, response);
                break;

            case "viewDetail": // NHUNG ƠI, PHẢI ĐỂ Ở ĐÂY MỚI CHẠY ĐƯỢC NÈ
                String id = request.getParameter("id");
                Import master = importDAO.getImportById(id);
                List<ImportDetail> details = importDAO.getDetailsByImportId(id);
                
                request.setAttribute("importMaster", master);
                request.setAttribute("importDetails", details);
                request.getRequestDispatcher("/import/view-import-detail.jsp").forward(request, response);
                break;

            case "prepareImport":
                request.setAttribute("providers", providerDAO.getAllProviders(""));
                request.setAttribute("products", productDAO.getSimpleList());
                request.getRequestDispatcher("/import/import-stock.jsp").forward(request, response);
                break;

            case "delete":
                providerDAO.delete(request.getParameter("id"));
                response.sendRedirect("ProviderServlet?action=list");
                break;

            case "list":
            default:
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
            try {
                String importId = request.getParameter("importId");
                String providerId = request.getParameter("finalMaNCC");
                String jsonData = request.getParameter("importListData");

                if (jsonData != null && !jsonData.isEmpty()) {
                    Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd").create();
                    Type listType = new TypeToken<ArrayList<ImportDetail>>(){}.getType();
                    List<ImportDetail> details = gson.fromJson(jsonData, listType);

                    double totalAmount = 0;
                    for (ImportDetail d : details) {
                        totalAmount += d.getTotalPrice();
                    }

                    boolean success = importDAO.saveImport(importId, providerId, totalAmount, details);
                    if (success) {
                        response.sendRedirect("ProviderServlet?action=history");
                    } else {
                        response.sendRedirect("ProviderServlet?action=prepareImport&status=error");
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }

        } else if ("add".equals(action)) {
            Provider p = new Provider(
                request.getParameter("id"), request.getParameter("name"),
                request.getParameter("address"), request.getParameter("phone"),
                request.getParameter("email")
            );
            providerDAO.insert(p);
            response.sendRedirect("ProviderServlet?action=list");

        } else if ("update".equals(action)) {
            Provider p = new Provider(
                request.getParameter("id"), request.getParameter("name"),
                request.getParameter("address"), request.getParameter("phone"),
                request.getParameter("email")
            );
            providerDAO.update(p);
            response.sendRedirect("ProviderServlet?action=list");
        }
    }
}