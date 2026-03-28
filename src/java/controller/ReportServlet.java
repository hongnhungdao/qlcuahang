package controller;

import com.example.model.InventoryReport;
import dao.ReportDAO; 
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ReportServlet", urlPatterns = {"/admin/reports"})
public class ReportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        String type = request.getParameter("type");
        if (type == null) type = "inventory";

        switch (type) {
            case "inventory":
                showInventory(request, response);
                break;
            case "revenue":
                showRevenue(request, response);
                break;
            case "expiry":
                showExpiry(request, response);
                break;
            default:
                showInventory(request, response);
                break;
        }
    }

    private void showInventory(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        ReportDAO rDao = new ReportDAO();
        List<InventoryReport> list = rDao.getInventoryData();
        
        request.setAttribute("inventoryList", list);
        
        // SỬA CHÍNH XÁC: Trỏ vào thư mục report
        request.getRequestDispatcher("/report/inventory-report.jsp").forward(request, response);
    }

    private void showRevenue(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setAttribute("totalRevenue", 5000000); 
        // SỬA CHÍNH XÁC: Trỏ vào thư mục report
        request.getRequestDispatcher("/report/revenue_report.jsp").forward(request, response);
    }

    private void showExpiry(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // SỬA CHÍNH XÁC: Trỏ vào thư mục report
        request.getRequestDispatcher("/report/expiry_report.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}