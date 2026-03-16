package controller;

import dao.ProviderDAO;
import dao.ImportDAO;
import dao.ProductDAO;
import model.Provider;
import model.Product;
import model.ImportDetail;
import model.Import;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.sql.Timestamp;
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
            case "prepareImport":
            case "importStock":
                request.setAttribute("providers", providerDAO.getAllProviders(""));
                request.setAttribute("products", productDAO.getAllProducts()); 
                request.getRequestDispatcher("/import/import-stock.jsp").forward(request, response);
                break;

            case "history":
            case "listImport":
                listImport(request, response);
                break;

            case "viewDetail":
                String id = request.getParameter("id");
                Import importMaster = importDAO.getImportById(id);
                List<ImportDetail> details = importDAO.getDetailsByImportId(id);
                request.setAttribute("importMaster", importMaster);
                request.setAttribute("importDetails", details);
                request.getRequestDispatcher("/import/view-import-detail.jsp").forward(request, response);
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
        String action = request.getParameter("action");

        if ("saveImport".equals(action)) {
            handleSaveImport(request, response);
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

    private void handleSaveImport(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String importId = request.getParameter("importId");
            String providerId = request.getParameter("providerId"); 
            String jsonData = request.getParameter("importListData");

            if (jsonData != null && !jsonData.isEmpty()) {
                Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd").create();
                Type listType = new TypeToken<ArrayList<ImportDetail>>(){}.getType();
                List<ImportDetail> details = gson.fromJson(jsonData, listType);

                BigDecimal totalAmount = BigDecimal.ZERO; 
                for (ImportDetail d : details) {
                    if (d.getTotalPrice() != null) {
                        totalAmount = totalAmount.add(d.getTotalPrice());
                    }
                }

                // Thực hiện lưu vào DB
                boolean success = importDAO.saveImport(importId, providerId, totalAmount, details);
                
                if (success) {
                    // Vì JSP dùng form.submit() nên phải dùng redirect ở đây
                    response.sendRedirect("ProviderServlet?action=history");
                } else {
                    response.sendRedirect("ProviderServlet?action=prepareImport&error=failed");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("ProviderServlet?action=prepareImport&error=exception");
        }
    }

    private void listImport(HttpServletRequest request, HttpServletResponse response) 
        throws ServletException, IOException {
        String fromDate = request.getParameter("fromDate");
        String toDate = request.getParameter("toDate");
        List<Import> list;

        if (fromDate != null && !fromDate.isEmpty() && toDate != null && !toDate.isEmpty()) {
            list = importDAO.getImportsByDate(fromDate, toDate);
        } else {
            list = importDAO.getAllImports();
        }

        request.setAttribute("importHistory", list);
        request.getRequestDispatcher("/import/list-import-stock.jsp").forward(request, response);
    }
}