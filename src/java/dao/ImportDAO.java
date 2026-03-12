package dao;

import model.Import;
import model.ImportDetail;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ImportDAO {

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
                item.setTotalAmount(rs.getDouble("TongTien"));
                item.setSupplierName(rs.getString("TenNCC"));
                list.add(item);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean saveImport(String importId, String providerId, double totalAmount, List<ImportDetail> details) {
        Connection conn = null;
        try {
            conn = new DB().getConnection();
            conn.setAutoCommit(false);

            String sqlPN = "INSERT INTO phieunhap (MaPN, MaNCC, NgayNhap, TongTien) VALUES (?, ?, NOW(), ?)";
            PreparedStatement psPN = conn.prepareStatement(sqlPN);
            psPN.setString(1, importId);
            psPN.setString(2, providerId);
            psPN.setDouble(3, totalAmount);
            psPN.executeUpdate();

            String sqlLo = "INSERT INTO lothuoc (MaLo, MaThuoc, SoLuongTon, GiaNhap, NgaySX, HSD) VALUES (?, ?, ?, ?, ?, ?)";
            String sqlUpdatePrice = "UPDATE thuoc SET GiaBan = ? WHERE MaThuoc = ?";
            String sqlGetProfit = "SELECT dm.TiLeLoiNhuan FROM danhmuc dm JOIN thuoc t ON t.MaDM = dm.MaDM WHERE t.MaThuoc = ?";

            PreparedStatement psLo = conn.prepareStatement(sqlLo);
            PreparedStatement psUpdatePrice = conn.prepareStatement(sqlUpdatePrice);
            PreparedStatement psGetProfit = conn.prepareStatement(sqlGetProfit);

            for (ImportDetail d : details) {
                psGetProfit.setString(1, d.getProductId());
                double profitMargin = 0;
                try (ResultSet rs = psGetProfit.executeQuery()) {
                    if (rs.next()) {
                        profitMargin = rs.getDouble("TiLeLoiNhuan");
                    }
                }
                double newSalePrice = d.getImportPrice() * (1 + profitMargin);

                psUpdatePrice.setDouble(1, newSalePrice);
                psUpdatePrice.setString(2, d.getProductId());
                psUpdatePrice.executeUpdate();

                psLo.setString(1, d.getBatchId());
                psLo.setString(2, d.getProductId());
                psLo.setInt(3, d.getQuantity());
                psLo.setDouble(4, d.getImportPrice());
                
                if (d.getManufacturingDate() != null) 
                    psLo.setDate(5, new java.sql.Date(d.getManufacturingDate().getTime()));
                else psLo.setNull(5, java.sql.Types.DATE);
                
                if (d.getExpiryDate() != null) 
                    psLo.setDate(6, new java.sql.Date(d.getExpiryDate().getTime()));
                else psLo.setNull(6, java.sql.Types.DATE);
                
                psLo.addBatch();
            }
            psLo.executeBatch();

            String sqlCT = "INSERT INTO chitietphieunhap (MaPN, MaThuoc, MaLo, DonViNhap, SoLuongNhap, GiaNhap, ThanhTien) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement psCT = conn.prepareStatement(sqlCT);
            for (ImportDetail d : details) {
                psCT.setString(1, importId);
                psCT.setString(2, d.getProductId());
                psCT.setString(3, d.getBatchId());
                psCT.setString(4, d.getUnit());
                psCT.setInt(5, d.getQuantity());
                psCT.setDouble(6, d.getImportPrice());
                psCT.setDouble(7, d.getTotalPrice());
                psCT.addBatch();
            }
            psCT.executeBatch();

            conn.commit();
            return true;
        } catch (Exception e) {
            if (conn != null) try { conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace(); 
            return false;
        } finally {
            if (conn != null) try { conn.close(); } catch (Exception e) {}
        }
    }    
    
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
                    p.setTotalAmount(rs.getDouble("TongTien"));
                    return p;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // Lấy danh sách thuốc chi tiết (ĐÃ SỬA ĐỂ LẤY NGÀY SX VÀ HSD)
    public List<ImportDetail> getDetailsByImportId(String id) {
        List<ImportDetail> list = new ArrayList<>();
        // JOIN thêm bảng lothuoc để lấy NgaySX (manufacturingDate) và HSD (expiryDate)
        String sql = "SELECT ct.*, t.TenThuoc, l.NgaySX, l.HSD " +
                     "FROM chitietphieunhap ct " +
                     "JOIN thuoc t ON ct.MaThuoc = t.MaThuoc " +
                     "LEFT JOIN lothuoc l ON ct.MaLo = l.MaLo AND ct.MaThuoc = l.MaThuoc " +
                     "WHERE ct.MaPN = ?";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ImportDetail d = new ImportDetail();
                    d.setProductId(rs.getString("MaThuoc"));
                    d.setProductName(rs.getString("TenThuoc"));
                    d.setBatchId(rs.getString("MaLo"));
                    d.setUnit(rs.getString("DonViNhap"));
                    d.setQuantity(rs.getInt("SoLuongNhap"));
                    d.setImportPrice(rs.getDouble("GiaNhap"));
                    d.setTotalPrice(rs.getDouble("ThanhTien"));
                    
                    // GÁN GIÁ TRỊ NGÀY THÁNG VÀO ĐỐI TƯỢNG
                    d.setManufacturingDate(rs.getDate("NgaySX"));
                    d.setExpiryDate(rs.getDate("HSD"));
                    
                    list.add(d);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Import> getImportsByDate(String fromDate, String toDate) {
        List<Import> list = new ArrayList<>();
        String sql = "SELECT p.MaPN, p.NgayNhap, p.TongTien, n.TenNCC FROM phieunhap p " +
                     "JOIN nhacungcap n ON p.MaNCC = n.MaNCC " +
                     "WHERE p.NgayNhap BETWEEN ? AND ? " +
                     "ORDER BY p.NgayNhap DESC";
        try (Connection conn = new DB().getConnection(); // Đã sửa từ DB.getConnection() sang new DB().getConnection() để đồng nhất
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fromDate + " 00:00:00");
            ps.setString(2, toDate + " 23:59:59");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Import i = new Import();
                i.setId(rs.getString("MaPN")); // Chuyển mapn -> MaPN
                i.setImportDate(rs.getTimestamp("NgayNhap")); // Chuyển ngaynhap -> NgayNhap
                i.setTotalAmount(rs.getDouble("TongTien")); // Chuyển tongtien -> TongTien
                i.setSupplierName(rs.getString("TenNCC")); // Chuyển tenncc -> TenNCC
                list.add(i);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}