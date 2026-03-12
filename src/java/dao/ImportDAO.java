package dao;

import dao.DB;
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

//public boolean saveImport(String importId, String providerId, double totalAmount, List<ImportDetail> details) {
//    Connection conn = null;
//    try {
//        conn = new DB().getConnection();
//        conn.setAutoCommit(false); // Bắt đầu Transaction
//
//        // BƯỚC 1: Lưu Phiếu Nhập
//        String sqlPN = "INSERT INTO phieunhap (MaPN, MaNCC, NgayNhap, TongTien) VALUES (?, ?, NOW(), ?)";
//        PreparedStatement psPN = conn.prepareStatement(sqlPN);
//        psPN.setString(1, importId);
//        psPN.setString(2, providerId);
//        psPN.setDouble(3, totalAmount);
//        psPN.executeUpdate();
//
//        // BƯỚC 2: Lưu vào bảng Lô Thuốc (Có tính toán Giá Bán dựa trên TiLeLoiNhuan)
//        // Lưu ý: Nhung nhớ thêm cột GiaBan vào bảng lothuoc trong database nhé
//        String sqlLo = "INSERT INTO lothuoc (MaLo, MaThuoc, SoLuongTon, GiaNhap, GiaBan, NgaySX, HSD) VALUES (?, ?, ?, ?, ?, ?, ?)";
//        
//        // Câu lệnh lấy tỉ lệ lợi nhuận từ bảng danhmuc thông qua bảng thuoc
//        String sqlGetProfit = "SELECT dm.TiLeLoiNhuan FROM danhmuc dm "
//                            + "JOIN thuoc t ON t.MaDM = dm.MaDM WHERE t.MaThuoc = ?";
//        
//        PreparedStatement psLo = conn.prepareStatement(sqlLo);
//        PreparedStatement psGetProfit = conn.prepareStatement(sqlGetProfit);
//
//        for (ImportDetail d : details) {
//            // 2.1: Lấy tỉ lệ lợi nhuận của thuốc này
//            psGetProfit.setString(1, d.getProductId());
//            double profitMargin = 0;
//            try (ResultSet rs = psGetProfit.executeQuery()) {
//                if (rs.next()) {
//                    profitMargin = rs.getDouble("TiLeLoiNhuan");
//                }
//            }
//
//            // 2.2: Tính giá bán = Giá Nhập * (1 + Tỉ lệ)
//            double calculatedSalePrice = d.getImportPrice() * (1 + profitMargin);
//
//            // 2.3: Đưa vào Batch lô thuốc
//            psLo.setString(1, d.getBatchId());
//            psLo.setString(2, d.getProductId());
//            psLo.setInt(3, d.getQuantity());
//            psLo.setDouble(4, d.getImportPrice());
//            psLo.setDouble(5, calculatedSalePrice); // Lưu giá bán vừa tính được
//            psLo.setDate(6, new java.sql.Date(d.getManufacturingDate().getTime()));
//            psLo.setDate(7, new java.sql.Date(d.getExpiryDate().getTime()));
//            psLo.addBatch();
//        }
//        psLo.executeBatch(); 
//
//        // BƯỚC 3: Lưu vào Chi Tiết Phiếu Nhập
//        String sqlCT = "INSERT INTO chitietphieunhap (MaPN, MaThuoc, MaLo, DonViNhap, SoLuongNhap, GiaNhap, ThanhTien) VALUES (?, ?, ?, ?, ?, ?, ?)";
//        PreparedStatement psCT = conn.prepareStatement(sqlCT);
//        for (ImportDetail d : details) {
//            psCT.setString(1, importId);
//            psCT.setString(2, d.getProductId());
//            psCT.setString(3, d.getBatchId());
//            psCT.setString(4, d.getUnit());
//            psCT.setInt(5, d.getQuantity());
//            psCT.setDouble(6, d.getImportPrice());
//            psCT.setDouble(7, d.getTotalPrice());
//            psCT.addBatch();
//        }
//        psCT.executeBatch();
//        
//        conn.commit(); // Thành công thì chốt dữ liệu
//        return true;
//    } catch (Exception e) {
//        if (conn != null) try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
//        e.printStackTrace();
//        return false;
//    } finally {
//        // Nhung nhớ đóng các connection/statement ở đây nhé
//        if (conn != null) try { conn.close(); } catch (Exception e) { e.printStackTrace(); }
//    }
//}
    
public boolean saveImport(String importId, String providerId, double totalAmount, List<ImportDetail> details) {
    Connection conn = null;
    try {
        conn = new DB().getConnection();
        conn.setAutoCommit(false);

        // Bước 1: Lưu Phiếu Nhập
        String sqlPN = "INSERT INTO phieunhap (MaPN, MaNCC, NgayNhap, TongTien) VALUES (?, ?, NOW(), ?)";
        PreparedStatement psPN = conn.prepareStatement(sqlPN);
        psPN.setString(1, importId);
        psPN.setString(2, providerId);
        psPN.setDouble(3, totalAmount);
        psPN.executeUpdate();

        // Bước 2: Xử lý từng sản phẩm
        String sqlLo = "INSERT INTO lothuoc (MaLo, MaThuoc, SoLuongTon, GiaNhap, NgaySX, HSD) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdatePrice = "UPDATE thuoc SET GiaBan = ? WHERE MaThuoc = ?";
        String sqlGetProfit = "SELECT dm.TiLeLoiNhuan FROM danhmuc dm JOIN thuoc t ON t.MaDM = dm.MaDM WHERE t.MaThuoc = ?";

        PreparedStatement psLo = conn.prepareStatement(sqlLo);
        PreparedStatement psUpdatePrice = conn.prepareStatement(sqlUpdatePrice);
        PreparedStatement psGetProfit = conn.prepareStatement(sqlGetProfit);

        for (ImportDetail d : details) {
            // TÍNH TOÁN LỢI NHUẬN
            psGetProfit.setString(1, d.getProductId());
            double profitMargin = 0;
            try (ResultSet rs = psGetProfit.executeQuery()) {
                if (rs.next()) {
                    profitMargin = rs.getDouble("TiLeLoiNhuan");
                }
            }
            double newSalePrice = d.getImportPrice() * (1 + profitMargin);

            // CẬP NHẬT GIÁ BÁN TRONG BẢNG THUOC
            psUpdatePrice.setDouble(1, newSalePrice);
            psUpdatePrice.setString(2, d.getProductId());
            psUpdatePrice.executeUpdate();

            // LƯU LÔ THUỐC
            psLo.setString(1, d.getBatchId());
            psLo.setString(2, d.getProductId());
            psLo.setInt(3, d.getQuantity());
            psLo.setDouble(4, d.getImportPrice());
            // Kiểm tra Date để tránh lỗi Null
            if (d.getManufacturingDate() != null) 
                psLo.setDate(5, new java.sql.Date(d.getManufacturingDate().getTime()));
            else psLo.setNull(5, java.sql.Types.DATE);
            
            if (d.getExpiryDate() != null) 
                psLo.setDate(6, new java.sql.Date(d.getExpiryDate().getTime()));
            else psLo.setNull(6, java.sql.Types.DATE);
            
            psLo.addBatch();
        }
        psLo.executeBatch();

        // Bước 3: Lưu Chi Tiết Phiếu Nhập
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
        System.out.println(">>> LƯU PHIẾU NHẬP THÀNH CÔNG!");
        return true;
    } catch (Exception e) {
        if (conn != null) try { conn.rollback(); } catch (Exception ex) {}
        // ĐÂY LÀ DÒNG QUAN TRỌNG NHẤT:
        System.out.println("!!! LỖI LƯU PHIẾU: " + e.getMessage());
        e.printStackTrace(); 
        return false;
    } finally {
        if (conn != null) try { conn.close(); } catch (Exception e) {}
    }
}    
    
        // Lấy thông tin tổng quát của phiếu (Ngày, Nhà cung cấp, Tổng tiền)
    public Import getImportById(String id) {
        String sql = "SELECT pn.*, ncc.TenNCC FROM phieunhap pn "
                   + "JOIN nhacungcap ncc ON pn.MaNCC = ncc.MaNCC WHERE pn.MaPN = ?";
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

    // Lấy danh sách thuốc chi tiết thuộc phiếu đó
    public List<ImportDetail> getDetailsByImportId(String id) {
        List<ImportDetail> list = new ArrayList<>();
        String sql = "SELECT ct.*, t.TenThuoc FROM chitietphieunhap ct "
                   + "JOIN thuoc t ON ct.MaThuoc = t.MaThuoc WHERE ct.MaPN = ?";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ImportDetail d = new ImportDetail();
                    d.setProductName(rs.getString("TenThuoc"));
                    d.setBatchId(rs.getString("MaLo"));
                    d.setUnit(rs.getString("DonViNhap"));
                    d.setQuantity(rs.getInt("SoLuongNhap"));
                    d.setImportPrice(rs.getDouble("GiaNhap"));
                    d.setTotalPrice(rs.getDouble("ThanhTien"));
                    list.add(d);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}