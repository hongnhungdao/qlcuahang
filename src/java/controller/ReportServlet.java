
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
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");
            String reportTarget = request.getParameter("reportTarget");
            String selectedYearStr = request.getParameter("selectedYear");

            java.time.LocalDate today = java.time.LocalDate.now();
            int yearForChart;

            // Xử lý logic thời gian
            if (selectedYearStr != null && !selectedYearStr.isEmpty()) {
                yearForChart = Integer.parseInt(selectedYearStr);
                if (startDateStr == null || !startDateStr.startsWith(selectedYearStr)) {
                    startDateStr = yearForChart + "-01-01";
                    endDateStr = yearForChart + "-12-31";
                }
            } else {
                yearForChart = today.getYear();
                if (startDateStr == null || startDateStr.isEmpty()) startDateStr = today.withDayOfMonth(1).toString();
                if (endDateStr == null || endDateStr.isEmpty()) endDateStr = today.toString();
            }

            if (reportTarget == null || reportTarget.isEmpty()) reportTarget = "time";

            ReportDAO rDao = new ReportDAO();

            // 1. Dữ liệu biểu đồ cột (12 tháng)
            java.util.Map<Integer, Double> monthlyMap = rDao.getRevenueByYear(yearForChart);
            String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
            for (int i = 1; i <= 12; i++) {
                request.setAttribute("data" + monthNames[i-1], monthlyMap.getOrDefault(i, 0.0));
            }

            // 2. LẤY DỮ LIỆU BẢNG VÀ TÍNH TỔNG (CHỈ TÍNH 1 LẦN)
            BigDecimal totalRevenue = BigDecimal.ZERO;

            if ("product".equals(reportTarget)) {
                // Lấy danh sách đầy đủ cho Bảng
                List<ProductRevenue> productList = rDao.getProductRevenue(startDateStr, endDateStr);
                request.setAttribute("productRevenueList", productList);

                // Lấy Top 10 cho Biểu đồ tròn 
                List<ProductRevenue> top10List = rDao.getTop10Products(startDateStr, endDateStr);
                request.setAttribute("top10Products", top10List);

                if (productList != null) {
                    for (ProductRevenue p : productList) {
                        totalRevenue = totalRevenue.add(p.getTotalRevenue());
                    }
                }
            } else {
                // Thống kê theo hóa đơn
                List<RevenueReport> list = rDao.getRevenueData(startDateStr, endDateStr);
                request.setAttribute("revenueList", list);
                if (list != null) {
                    for (RevenueReport item : list) {
                        totalRevenue = totalRevenue.add(item.getTotalAmount());
                    }
                }
            }

            // 3. Đẩy dữ liệu sang JSP
            request.setAttribute("selectedYear", yearForChart);
            request.setAttribute("startDate", startDateStr);
            request.setAttribute("endDate", endDateStr);
            request.setAttribute("reportTarget", reportTarget);
            request.setAttribute("totalRevenue", totalRevenue);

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
                filterStatus = "all"; 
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