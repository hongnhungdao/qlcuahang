package dao;

import com.example.model.InventoryReport;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {
    public List<InventoryReport> getInventoryData() {
        List<InventoryReport> list = new ArrayList<>();
        
        // SQL dùng tên cột gốc trong DB của bạn
        String sql = "SELECT t.MaThuoc, t.TenThuoc, d.TenLoai, t.SoLuong, t.DonViTinh " +
                     "FROM thuoc t " +
                     "JOIN danhmuc d ON t.MaDanhMuc = d.MaDanhMuc";
        
        try (Connection conn = DB.getConnection();
             PreparedStatement st = conn.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            
            while (rs.next()) {
                // Lấy dữ liệu bằng tên cột Tiếng Việt chính xác trong MySQL
                String ma = rs.getString("MaThuoc");
                String ten = rs.getString("TenThuoc");
                String loai = rs.getString("TenLoai");
                int sl = rs.getInt("SoLuong");
                String dvt = rs.getString("DonViTinh");

                // Đổ vào Constructor của Model (productId, productName, categoryName, stockQuantity, unit)
                list.add(new InventoryReport(ma, ten, loai, sl, dvt));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
}