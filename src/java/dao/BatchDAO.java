package dao;

import dao.DB;
import static dao.DB.getConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Batch;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class BatchDAO extends DB {

    /**
     * Lấy danh sách lô thuốc còn hàng, join với bảng Thuoc để lấy thông tin chi tiết.
     * Sắp xếp theo HSD (Hạn sử dụng) tăng dần để bán hàng hạn ngắn trước.
     */
    public List<Batch> getActiveBatchesOrderByExpiry() {
        List<Batch> list = new ArrayList<>();
        
        // Truy vấn lấy thông tin lô hàng và thông tin thuốc đi kèm
        String sql = "SELECT lt.MaLo, lt.MaThuoc, lt.SoLuongTon, lt.GiaNhap, lt.GiaBan, lt.HSD, "
                   + "t.TenThuoc, t.DonViCoBan, t.DonViLon, t.TyLeQuyDoi "
                   + "FROM LoThuoc lt "
                   + "JOIN Thuoc t ON lt.MaThuoc = t.MaThuoc "
                   + "WHERE lt.SoLuongTon > 0 ORDER BY lt.HSD ASC";

        try (Connection conn = getConnection();
             PreparedStatement st = conn.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {

            while (rs.next()) {
                Batch batch = new Batch();
                batch.setBatchId(rs.getString("MaLo"));
                batch.setProductId(rs.getString("MaThuoc"));
                batch.setQuantity(rs.getInt("SoLuongTon"));
                batch.setImportPrice(rs.getBigDecimal("GiaNhap"));
                batch.setExpiryDate(rs.getDate("HSD"));
                batch.setProductName(rs.getString("TenThuoc"));
                batch.setBaseUnit(rs.getString("DonViCoBan"));
                batch.setUnit(rs.getString("DonViLon"));

                // Chuyển tên biến quy đổi sang tiếng Anh
                int conversionRate = rs.getInt("TyLeQuyDoi");
                BigDecimal originalSalePrice = rs.getBigDecimal("GiaBan");

                // LOGIC: Nếu đơn vị nhỏ là "ml" -> Giữ nguyên giá đơn vị lớn và ép tỷ lệ về 1
                if (batch.getBaseUnit() != null && batch.getBaseUnit().equalsIgnoreCase("ml")) {
                    batch.setSalePrice(originalSalePrice);
                    // Ép conversionRate về 1 để tránh việc JavaScript nhân thêm thể tích vào giá
                    batch.setConversionRate("1"); 
                } else {
                    // Với thuốc viên/vỉ: Giá đơn vị nhỏ = Giá lớn / Tỷ lệ quy đổi
                    if (conversionRate > 0 && originalSalePrice != null) {
                        batch.setSalePrice(originalSalePrice.divide(new BigDecimal(conversionRate), 0, RoundingMode.HALF_UP));
                        batch.setConversionRate(String.valueOf(conversionRate));
                    } else {
                        batch.setSalePrice(originalSalePrice);
                        batch.setConversionRate(String.valueOf(conversionRate));
                    }
                }
                list.add(batch);
            }
        } catch (Exception e) {
            // Giữ thông báo lỗi tiếng Việt để bạn dễ debug
            System.err.println("Lỗi tại BatchDAO.getActiveBatchesOrderByExpiry: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Cập nhật số lượng tồn kho sau khi bán (trừ theo mã lô cụ thể)
     */
    public boolean updateBatchStock(String batchId, int quantitySold) {
        String sql = "UPDATE LoThuoc SET SoLuongTon = SoLuongTon - ? WHERE MaLo = ?";
        try (Connection conn = getConnection();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, quantitySold);
            st.setString(2, batchId);
            return st.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Lỗi khi cập nhật tồn kho lô hàng: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}