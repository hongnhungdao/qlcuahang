
package dao;

import model.Import;
import model.ImportDetail;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class ImportDAO {

    // 1. LẤY LỊCH SỬ NHẬP THEO NGÀY
    public List<Import> getImportsByDate(String fromDate, String toDate) {
        List<Import> list = new ArrayList<>();
        String sql = "SELECT p.MaPN, p.NgayNhap, p.TongTien, n.TenNCC FROM phieunhap p " +
                     "JOIN nhacungcap n ON p.MaNCC = n.MaNCC " +
                     "WHERE p.NgayNhap BETWEEN ? AND ? " +
                     "ORDER BY p.NgayNhap DESC";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fromDate + " 00:00:00");
            ps.setString(2, toDate + " 23:59:59");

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

    // 2. HIỂN THỊ CHI TIẾT PHIẾU NHẬP
    public List<ImportDetail> getDetailsByImportId(String importId) {
        List<ImportDetail> list = new ArrayList<>();
        String sql = "SELECT ct.*, t.TenThuoc, l.NgaySX, l.HSD " +
                     "FROM chitietphieunhap ct " +
                     "JOIN thuoc t ON ct.MaThuoc = t.MaThuoc " +
                     "LEFT JOIN lothuoc l ON ct.MaLo = l.MaLo AND ct.MaThuoc = l.MaThuoc " +
                     "WHERE ct.MaPN = ?";
        
        try (Connection conn = new DB().getConnection();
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

    // 3. HÀM QUAN TRỌNG: LƯU PHIẾU NHẬP & LÔ THUỐC (FIXED)

    
    public boolean saveImport(String importId, String providerId, BigDecimal totalAmount, List<ImportDetail> details) {
    Connection conn = null;
    try {
        conn = new DB().getConnection();
        conn.setAutoCommit(false); // Bắt đầu giao dịch

        // 1. Lưu Phôi Phiếu Nhập (Giữ nguyên code của bạn)
        String sqlPN = "INSERT INTO phieunhap (MaPN, MaNCC, NgayNhap, TongTien) VALUES (?, ?, NOW(), ?)";
        PreparedStatement psPN = conn.prepareStatement(sqlPN);
        psPN.setString(1, importId);
        psPN.setString(2, providerId);
        psPN.setBigDecimal(3, totalAmount);
        psPN.executeUpdate();

        // 2. Chuẩn bị câu lệnh cho Lô thuốc và Chi tiết
        // Chú ý: bảng lothuoc giữ nguyên 7 dấu hỏi (?)
        String sqlLo = "INSERT INTO lothuoc (MaLo, MaThuoc, SoLuongTon, GiaNhap, GiaBan, NgaySX, HSD) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        // FIX: Thêm cột DonVi vào sqlCT (Tăng lên 7 dấu hỏi ?)
        String sqlCT = "INSERT INTO chitietphieunhap (MaPN, MaThuoc, MaLo, SoLuongNhap, DonViNhap, GiaNhap, ThanhTien) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        PreparedStatement psLo = conn.prepareStatement(sqlLo);
        PreparedStatement psCT = conn.prepareStatement(sqlCT);

        for (ImportDetail d : details) {
            // A. Lưu vào bảng lothuoc (Giữ nguyên logic xử lý của bạn)
            psLo.setString(1, d.getBatchId());
            psLo.setString(2, d.getProductId());
            psLo.setInt(3, d.getQuantity());
            psLo.setBigDecimal(4, d.getImportPrice());
            psLo.setBigDecimal(5, d.getSalePrice()); 
            
            psLo.setDate(6, d.getManufacturingDate() != null ? new java.sql.Date(d.getManufacturingDate().getTime()) : null);
            psLo.setDate(7, d.getExpiryDate() != null ? new java.sql.Date(d.getExpiryDate().getTime()) : null);
            psLo.addBatch();

            // B. Lưu vào bảng chitietphieunhap (Cập nhật thêm DonVi)
            psCT.setString(1, importId);
            psCT.setString(2, d.getProductId());
            psCT.setString(3, d.getBatchId());
            psCT.setInt(4, d.getQuantity());
            
            // Lấy đơn vị từ model (unit) để lưu vào cột DonVi
            psCT.setString(5, d.getUnit()); 
            
            psCT.setBigDecimal(6, d.getImportPrice()); // Dịch chuyển vị trí sang 6
            psCT.setBigDecimal(7, d.getTotalPrice());  // Dịch chuyển vị trí sang 7
            psCT.addBatch();
        }

        psLo.executeBatch();
        psCT.executeBatch();
        
        conn.commit(); // Xác nhận lưu tất cả
        return true;
    } catch (Exception e) {
        if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        e.printStackTrace();
  
        return false;
    } finally {
        if (conn != null) try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
    }
}
    // 4. LẤY PHIẾU THEO ID
    public Import getImportById(String id) {
        String sql = "SELECT pn.MaPN, pn.NgayNhap, pn.TongTien, ncc.TenNCC " +
                     "FROM phieunhap pn JOIN nhacungcap ncc ON pn.MaNCC = ncc.MaNCC WHERE pn.MaPN = ?";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Import p = new Import();
                    p.setId(rs.getString("MaPN"));
                    p.setSupplierName(rs.getString("TenNCC"));
                    p.setImportDate(rs.getTimestamp("NgayNhap"));
                    p.setTotalAmount(rs.getBigDecimal("TongTien"));
                    return p;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // 5. LẤY TOÀN BỘ DANH SÁCH (Cho trang lịch sử)
    public List<Import> getAllImports() {
        List<Import> list = new ArrayList<>();
        String sql = "SELECT pn.MaPN, pn.NgayNhap, pn.TongTien, ncc.TenNCC " +
                     "FROM phieunhap pn JOIN nhacungcap ncc ON pn.MaNCC = ncc.MaNCC " +
                     "ORDER BY pn.NgayNhap DESC";
        try (Connection conn = new DB().getConnection();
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