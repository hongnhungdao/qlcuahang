
package controller;

import model.InventoryReport;
import model.ExpiredReport;
import model.RevenueReport;
import model.ProductRevenue;
import dao.ReportDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;

@WebServlet(name = "ReportServlet", urlPatterns = {"/admin/reports"})
public class ReportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        String type = request.getParameter("type");
        if (type == null || type.isEmpty()) {
            type = "inventory";
        }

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
    try {
        // Lấy filterStatus từ request, nếu null (lần đầu nhấn vào) thì mặc định là "all"
        String filterStatus = request.getParameter("filterStatus");
        if (filterStatus == null || filterStatus.isEmpty()) {
            filterStatus = "all";
        }

        ReportDAO rDao = new ReportDAO();
        // Truyền filterStatus vào DAO
        List<InventoryReport> list = rDao.getInventoryData(filterStatus);

        // Gửi filterStatus về lại JSP để ô Select hiển thị đúng lựa chọn hiện tại
        request.setAttribute("currentFilter", filterStatus);
        request.setAttribute("inventoryList", list);
        
        request.getRequestDispatcher("/report/inventory-report.jsp").forward(request, response);
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    private void showRevenue(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        try {
            // 1. Lấy tham số từ request
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");
            String reportTarget = request.getParameter("reportTarget");

            // 2. XỬ LÝ MẶC ĐỊNH (Quan trọng nhất)
            java.time.LocalDate today = java.time.LocalDate.now();

            // Nếu startDate trống -> Lấy ngày 1 của tháng hiện tại
            if (startDateStr == null || startDateStr.isEmpty()) {
                startDateStr = today.withDayOfMonth(1).toString(); // Kết quả: 2026-03-01
            }

            // Nếu endDate trống -> Lấy ngày hôm nay
            if (endDateStr == null || endDateStr.isEmpty()) {
                endDateStr = today.toString(); // Kết quả: 2026-03-30
            }

            // Mặc định kiểu thống kê là theo thời gian (hóa đơn)
            if (reportTarget == null || reportTarget.isEmpty()) {
                reportTarget = "time";
            }

            // 3. Gọi DAO lấy dữ liệu
            ReportDAO rDao = new ReportDAO();
            BigDecimal totalRevenue = BigDecimal.ZERO;

            if ("product".equals(reportTarget)) {
                List<ProductRevenue> productList = rDao.getProductRevenue(startDateStr, endDateStr);
                request.setAttribute("productRevenueList", productList);
                // Tính tổng doanh thu cho thẻ Card
                for (ProductRevenue p : productList) {
                    totalRevenue = totalRevenue.add(p.getTotalRevenue());
                }
            } else {
                List<RevenueReport> list = rDao.getRevenueData(startDateStr, endDateStr);
                request.setAttribute("revenueList", list);
                // Tính tổng doanh thu cho thẻ Card
                for (RevenueReport item : list) {
                    totalRevenue = totalRevenue.add(item.getTotalAmount());
                }
            }

            // 4. Đẩy dữ liệu sang JSP
            request.setAttribute("totalRevenue", totalRevenue);
            request.setAttribute("reportTarget", reportTarget);
            request.setAttribute("startDate", startDateStr);
            request.setAttribute("endDate", endDateStr);

            request.getRequestDispatcher("/report/revenue-report.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void showExpiry(HttpServletRequest request, HttpServletResponse response) 
        throws ServletException, IOException {
    try {
        String filterStatus = request.getParameter("filterStatus");
        if (filterStatus == null || filterStatus.isEmpty()) {
            filterStatus = "all"; // Mặc định hiển thị tất cả
        }

        ReportDAO rDao = new ReportDAO();
        List<ExpiredReport> list = rDao.getExpiredData(filterStatus);

        request.setAttribute("currentFilter", filterStatus); // Gửi lại để giữ trạng thái ô Select
        request.setAttribute("expiredList", list);
        request.getRequestDispatcher("/report/expired-report.jsp").forward(request, response);
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}