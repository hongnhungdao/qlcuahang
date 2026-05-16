
package dao;

import model.InventoryReport;
import model.ExpiredReport; 
import model.RevenueReport;
import model.ProductRevenue;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {
// --- CHỨC NĂNG 1: THỐNG KÊ TỒN KHO ---
    public List<InventoryReport> getInventoryData(String status) {
        List<InventoryReport> list = new ArrayList<>();
        
        String sql = "SELECT t.MaThuoc, t.TenThuoc, d.TenLoai, " +
                     "CASE " +
                     "  WHEN LOWER(t.DonViCoBan) = 'ml' OR t.DonViCoBan LIKE N'%ống%' THEN t.DonViLon " +
                     "  ELSE t.DonViCoBan " +
                     "END AS DonViHienThi, " +
                     "COALESCE(SUM(lt.SoLuongTon), 0) AS SoLuongHienThi " +
                     "FROM thuoc t " +
                     "LEFT JOIN danhmuc d ON CAST(t.MaDM AS CHAR) = CAST(d.MaDM AS CHAR) " +
                     "LEFT JOIN lothuoc lt ON CAST(t.MaThuoc AS CHAR) = CAST(lt.MaThuoc AS CHAR) " +
                     "GROUP BY t.MaThuoc, t.TenThuoc, d.TenLoai, t.DonViCoBan, t.DonViLon ";

        if ("dahet".equals(status)) {
            sql += " HAVING SoLuongHienThi <= 0 ";
        } else if ("saphet".equals(status)) {
            sql += " HAVING ((LOWER(t.DonViCoBan) = 'ml' OR t.DonViCoBan LIKE N'%ống%') AND SoLuongHienThi > 0 AND SoLuongHienThi <= 3) " +
                   "    OR (NOT (LOWER(t.DonViCoBan) = 'ml' OR t.DonViCoBan LIKE N'%ống%') AND SoLuongHienThi > 0 AND SoLuongHienThi <= 30) ";
        } else if ("ondinh".equals(status)) {
            sql += " HAVING ((LOWER(t.DonViCoBan) = 'ml' OR t.DonViCoBan LIKE N'%ống%') AND SoLuongHienThi > 3) " +
                   "    OR (NOT (LOWER(t.DonViCoBan) = 'ml' OR t.DonViCoBan LIKE N'%ống%') AND SoLuongHienThi > 30) ";
        }
        
        sql += " ORDER BY SoLuongHienThi ASC";

        try (Connection conn = DB.getConnection();
             PreparedStatement st = conn.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                list.add(new InventoryReport(
                    rs.getString("MaThuoc"),
                    rs.getString("TenThuoc"),
                    rs.getString("TenLoai") == null ? "Chưa phân loại" : rs.getString("TenLoai"),
                    rs.getInt("SoLuongHienThi"),
                    rs.getString("DonViHienThi")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }    
    
    // --- CHỨC NĂNG 2: THỐNG KÊ THUỐC SẮP HẾT HẠN ---
   // --- CHỨC NĂNG 2: THỐNG KÊ THUỐC SẮP HẾT HẠN ---
    public List<ExpiredReport> getExpiredData(String filterStatus) {
        List<ExpiredReport> list = new ArrayList<>();
        
        String sql = "SELECT lt.MaThuoc, t.TenThuoc, d.TenLoai, lt.MaLo, lt.HSD, lt.SoLuongTon, " +
                     "DATEDIFF(lt.HSD, CURDATE()) AS DaysLeft " +
                     "FROM lothuoc lt " +
                     "JOIN thuoc t ON CAST(lt.MaThuoc AS CHAR) = CAST(t.MaThuoc AS CHAR) " +
                     "LEFT JOIN danhmuc d ON CAST(t.MaDM AS CHAR) = CAST(d.MaDM AS CHAR) " +
                     "WHERE lt.SoLuongTon > 0 "; 

        if ("nguycap".equals(filterStatus)) {
            sql += " AND DATEDIFF(lt.HSD, CURDATE()) > 0 AND DATEDIFF(lt.HSD, CURDATE()) <= 30 ";
        } else if ("canxuly".equals(filterStatus)) {
            sql += " AND DATEDIFF(lt.HSD, CURDATE()) > 30 AND DATEDIFF(lt.HSD, CURDATE()) <= 90 ";
        } else if ("dahethan".equals(filterStatus)) {
            sql += " AND DATEDIFF(lt.HSD, CURDATE()) <= 0 ";
        } 
        // Bỏ đi giới hạn 180 ngày ở mệnh đề else để trạng thái "Tất cả" hiện ĐẦY ĐỦ các lô tồn kho

        sql += " ORDER BY lt.HSD ASC";

        try (Connection conn = DB.getConnection();
             PreparedStatement st = conn.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            
            while (rs.next()) {
                ExpiredReport report = new ExpiredReport();
                report.setProductId(rs.getString("MaThuoc"));
                report.setProductName(rs.getString("TenThuoc"));
                report.setCategoryName(rs.getString("TenLoai") == null ? "Khác" : rs.getString("TenLoai"));
                report.setBatchId(rs.getString("MaLo"));
                report.setExpiryDate(rs.getDate("HSD"));
                report.setStockQuantity(rs.getInt("SoLuongTon"));
                report.setDaysLeft(rs.getInt("DaysLeft"));
                list.add(report);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- CHỨC NĂNG 3: BÁO CÁO DOANH THU TỔNG QUAN ---
    public List<RevenueReport> getRevenueData(String startDate, String endDate) {
        List<RevenueReport> list = new ArrayList<>();
        
        String sql = "SELECT h.MaHD, h.NgayBan, h.TongTien, n.HoTen AS TenNV, k.HoTen AS TenKH " +
                     "FROM hoadon h " +
                     "LEFT JOIN nhanvien n ON CAST(h.MaNV AS CHAR) = CAST(n.MaNV AS CHAR) " +
                     "LEFT JOIN khachhang k ON CAST(h.MaKH AS CHAR) = CAST(k.MaKH AS CHAR) " +
                     "WHERE h.NgayBan BETWEEN ? AND ? " +
                     "ORDER BY h.NgayBan DESC";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, startDate + " 00:00:00");
            ps.setString(2, endDate + " 23:59:59");
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RevenueReport report = new RevenueReport();
                    report.setOrderId(rs.getString("MaHD"));
                    report.setOrderDate(rs.getTimestamp("NgayBan"));
                    report.setTotalAmount(rs.getBigDecimal("TongTien"));
                    report.setEmployeeName(rs.getString("TenNV"));
                    report.setCustomerName(rs.getString("TenKH") != null ? rs.getString("TenKH") : "Khách lẻ");
                    list.add(report);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- CHỨC NĂNG 4: BÁO CÁO DOANH THU THEO SẢN PHẨM ---
    public List<ProductRevenue> getProductRevenue(String startDate, String endDate) {
        List<ProductRevenue> list = new ArrayList<>();
        
        String sql = "SELECT t.MaThuoc, t.TenThuoc, " +
                     "CASE " +
                     "  WHEN LOWER(t.DonViCoBan) = 'ml' OR t.DonViCoBan LIKE N'%ống%' THEN t.DonViLon " +
                     "  ELSE t.DonViCoBan " +
                     "END AS DonViHienThi, " +
                     "CAST(SUM(ct.SoLuongBan) AS SIGNED) AS TongSoLuongBan, " +
                     "SUM(ct.ThanhTien) as TongDoanhThu " +
                     "FROM chitiethoadon ct " +
                     "JOIN hoadon h ON CAST(ct.MaHD AS CHAR) = CAST(h.MaHD AS CHAR) " +
                     "JOIN thuoc t ON CAST(ct.MaThuoc AS CHAR) = CAST(t.MaThuoc AS CHAR) " +
                     "WHERE h.NgayBan BETWEEN ? AND ? " +
                     "GROUP BY t.MaThuoc, t.TenThuoc, t.DonViCoBan, t.DonViLon, t.TyLeQuyDoi " +
                     "ORDER BY TongDoanhThu DESC";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, startDate + " 00:00:00");
            ps.setString(2, endDate + " 23:59:59");
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductRevenue p = new ProductRevenue();
                    p.setProductId(rs.getString("MaThuoc"));
                    p.setProductName(rs.getString("TenThuoc"));
                    p.setUnit(rs.getString("DonViHienThi"));
                    p.setTotalQuantity(rs.getInt("TongSoLuongBan"));
                    p.setTotalRevenue(rs.getBigDecimal("TongDoanhThu"));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
  public Map<Integer, Double> getRevenueByYear(int year) {
    Map<Integer, Double> reportData = new LinkedHashMap<>();
    // Khởi tạo 12 tháng với giá trị 0
    for (int i = 1; i <= 12; i++) reportData.put(i, 0.0);

    String sql = "SELECT MONTH(NgayBan) as Thang, SUM(TongTien) as DoanhThu " +
                 "FROM hoadon WHERE YEAR(NgayBan) = ? " +
                 "GROUP BY MONTH(NgayBan)";
    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, year);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            reportData.put(rs.getInt("Thang"), rs.getDouble("DoanhThu"));
        }
    } catch (Exception e) { e.printStackTrace(); }
    return reportData;
  }  
  
// Sửa lại hàm này trong file ReportDAO.java
public List<ProductRevenue> getTop10Products(String startDate, String endDate) {
    List<ProductRevenue> list = new ArrayList<>();
    
    // XÓA "TOP 10" ở đầu và THÊM "LIMIT 10" ở cuối câu SQL
    String sql = "SELECT t.MaThuoc, t.TenThuoc, SUM(ct.ThanhTien) as DoanhThu " +
                 "FROM chitiethoadon ct " +
                 "JOIN thuoc t ON ct.MaThuoc = t.MaThuoc " +
                 "JOIN hoadon h ON ct.MaHD = h.MaHD " +
                 "WHERE h.NgayBan BETWEEN ? AND ? " +
                 "GROUP BY t.MaThuoc, t.TenThuoc " +
                 "ORDER BY DoanhThu DESC LIMIT 10"; // Chuẩn MySQL là LIMIT ở đây

    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        
        // Nhớ cộng thêm giờ để lấy đủ dữ liệu trong ngày
        ps.setString(1, startDate + " 00:00:00");
        ps.setString(2, endDate + " 23:59:59");
        
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            ProductRevenue p = new ProductRevenue();
            p.setProductId(rs.getString("MaThuoc"));
            p.setProductName(rs.getString("TenThuoc"));
            p.setTotalRevenue(rs.getBigDecimal("DoanhThu"));
            list.add(p);
        }
    } catch (Exception e) { 
        e.printStackTrace(); 
    }
    return list;
}
  
}