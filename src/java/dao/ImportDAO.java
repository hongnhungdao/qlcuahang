package dao;

import model.Import;
import model.ImportDetail;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class ImportDAO {

    // 1. LẤY LỊCH SỬ NHẬP THEO NGÀY (Đã sửa LEFT JOIN và hàm DATE)
    public List<Import> getImportsByDate(String fromDate, String toDate) {
        List<Import> list = new ArrayList<>();
        String sql = "SELECT p.MaPN, p.NgayNhap, p.TongTien, n.TenNCC FROM phieunhap p " +
                     "LEFT JOIN nhacungcap n ON p.MaNCC = n.MaNCC " +
                     "WHERE DATE(p.NgayNhap) BETWEEN ? AND ? " +
                     "ORDER BY p.NgayNhap DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fromDate);
            ps.setString(2, toDate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Import i = new Import();
                    i.setId(rs.getString("MaPN"));
                    i.setImportDate(rs.getTimestamp("NgayNhap"));
                    i.setTotalAmount(rs.getBigDecimal("TongTien"));
                    i.setSupplierName(rs.getString("TenNCC"));
                    list.add(i);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 2. HIỂN THỊ CHI TIẾT PHIẾU NHẬP (Giữ nguyên code của bạn)
    public List<ImportDetail> getDetailsByImportId(String importId) {
        List<ImportDetail> list = new ArrayList<>();
        String sql = "SELECT ct.*, t.TenThuoc, l.NgaySX, l.HSD " +
                     "FROM chitietphieunhap ct " +
                     "JOIN thuoc t ON ct.MaThuoc = t.MaThuoc " +
                     "LEFT JOIN lothuoc l ON ct.MaLo = l.MaLo " +
                     "WHERE ct.MaPN = ?";
        
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, importId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ImportDetail d = new ImportDetail();
                    d.setProductId(rs.getString("MaThuoc"));
                    d.setProductName(rs.getString("TenThuoc"));
                    d.setBatchId(rs.getString("MaLo"));
                    d.setQuantity(rs.getInt("SoLuongNhap"));
                    d.setImportPrice(rs.getBigDecimal("GiaNhap"));
                    d.setTotalPrice(rs.getBigDecimal("ThanhTien"));
                    d.setManufacturingDate(rs.getDate("NgaySX"));
                    d.setExpiryDate(rs.getDate("HSD"));
                    list.add(d);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 3. HÀM LƯU PHIẾU NHẬP (Đã khớp 100% cấu trúc CSDL của bạn)
    public boolean saveImport(String importId, String providerId, BigDecimal totalAmount, List<ImportDetail> details) {
        Connection conn = null;
        try {
            conn = DB.getConnection();
            conn.setAutoCommit(false); 

            // 1. Lưu phieunhap (4 cột)
            String sqlImport = "INSERT INTO phieunhap (MaPN, MaNCC, NgayNhap, TongTien) VALUES (?, ?, NOW(), ?)";
            try (PreparedStatement psImport = conn.prepareStatement(sqlImport)) {
                psImport.setString(1, importId.trim());
                psImport.setString(2, providerId.trim());
                psImport.setBigDecimal(3, totalAmount);
                psImport.executeUpdate();
            }

            // 2. Các câu lệnh SQL
            String sqlGetInfo = "SELECT DonViCoBan, TyLeQuyDoi FROM thuoc WHERE MaThuoc = ?";
            // Bảng lothuoc (7 cột)
            String sqlBatch = "INSERT INTO lothuoc (MaLo, MaThuoc, SoLuongTon, GiaNhap, NgaySX, HSD, GiaBan) VALUES (?, ?, ?, ?, ?, ?, ?)";
            // Bảng chitietphieunhap (7 cột)
            String sqlDetail = "INSERT INTO chitietphieunhap (MaPN, MaThuoc, MaLo, SoLuongNhap, GiaNhap, ThanhTien, DonViNhap) VALUES (?, ?, ?, ?, ?, ?, ?)";

            for (ImportDetail detail : details) {
                int conversionRate = 1;
                String baseUnit = "";
                try (PreparedStatement psInfo = conn.prepareStatement(sqlGetInfo)) {
                    psInfo.setString(1, detail.getProductId().trim());
                    try (ResultSet rs = psInfo.executeQuery()) {
                        if (rs.next()) {
                            baseUnit = rs.getString("DonViCoBan");
                            conversionRate = rs.getInt("TyLeQuyDoi");
                        }
                    }
                }

                int actualStock = detail.getQuantity();
                if (baseUnit != null && !baseUnit.equalsIgnoreCase("ml") && !baseUnit.equalsIgnoreCase("ống")) {
                    if (conversionRate > 0) actualStock = detail.getQuantity() * conversionRate;
                }

                try (PreparedStatement psBatch = conn.prepareStatement(sqlBatch)) {
                    psBatch.setString(1, detail.getBatchId().trim());
                    psBatch.setString(2, detail.getProductId().trim());
                    psBatch.setInt(3, actualStock);
                    psBatch.setBigDecimal(4, detail.getImportPrice());
                    psBatch.setDate(5, detail.getManufacturingDate() != null ? new java.sql.Date(detail.getManufacturingDate().getTime()) : null);
                    psBatch.setDate(6, detail.getExpiryDate() != null ? new java.sql.Date(detail.getExpiryDate().getTime()) : null);
                    psBatch.setBigDecimal(7, detail.getSalePrice()); 
                    psBatch.executeUpdate();
                }

                try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail)) {
                    psDetail.setString(1, importId.trim());
                    psDetail.setString(2, detail.getProductId().trim());
                    psDetail.setString(3, detail.getBatchId().trim());
                    psDetail.setInt(4, detail.getQuantity());
                    psDetail.setBigDecimal(5, detail.getImportPrice());
                    psDetail.setBigDecimal(6, detail.getTotalPrice());
                    psDetail.setString(7, detail.getUnit());
                    psDetail.executeUpdate();
                }
            }
            conn.commit();
            return true;
        } catch (Exception e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    } 

    // 4. LẤY PHIẾU THEO ID (Giữ nguyên của bạn, thêm LEFT JOIN)
    public Import getImportById(String id) {
    String sql = "SELECT pn.*, ncc.TenNCC, ncc.DiaChi, ncc.SoDienThoai, ncc.Email " +
                 "FROM phieunhap pn " +
                 "JOIN nhacungcap ncc ON pn.MaNCC = ncc.MaNCC " +
                 "WHERE pn.MaPN = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Import p = new Import();
                    p.setId(rs.getString("MaPN"));
                    p.setSupplierName(rs.getString("TenNCC"));
                    // --- ĐỔ DỮ LIỆU VÀO ĐÂY ---
                    p.setSupplierAddress(rs.getString("DiaChi"));
                    p.setSupplierPhone(rs.getString("SoDienThoai"));
                    p.setSupplierEmail(rs.getString("Email"));
                    p.setImportDate(rs.getTimestamp("NgayNhap"));
                    p.setTotalAmount(rs.getBigDecimal("TongTien"));
                    return p;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // 5. LẤY TOÀN BỘ DANH SÁCH (Đã sửa LEFT JOIN)
    public List<Import> getAllImports() {
        List<Import> list = new ArrayList<>();
        String sql = "SELECT pn.MaPN, pn.NgayNhap, pn.TongTien, ncc.TenNCC " +
                     "FROM phieunhap pn LEFT JOIN nhacungcap ncc ON pn.MaNCC = ncc.MaNCC " +
                     "ORDER BY pn.NgayNhap DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Import item = new Import();
                item.setId(rs.getString("MaPN")); 
                item.setImportDate(rs.getTimestamp("NgayNhap"));                
                item.setTotalAmount(rs.getBigDecimal("TongTien"));
                item.setSupplierName(rs.getString("TenNCC"));
                list.add(item);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}