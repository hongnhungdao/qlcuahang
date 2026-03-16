package dao;

import dao.DB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Batch;
import java.math.BigDecimal;

public class BatchDAO extends DB{

    /**
     * Lấy danh sách lô thuốc còn hàng, join với bảng Thuoc để lấy thông tin chi tiết.
     * Sắp xếp theo HSD (Hạn sử dụng) tăng dần để bán hàng hạn ngắn trước.
     */
//    public List<Batch> getActiveBatchesOrderByExpiry() {
//        List<Batch> list = new ArrayList<>();
//
//        String sql = "SELECT lt.MaLo, lt.MaThuoc, lt.SoLuongTon, lt.GiaNhap, lt.GiaBan, lt.HSD, " +
//                     "t.TenThuoc, t.DonViCoBan, t.DonViLon, t.TyLeQuyDoi " +
//                     "FROM LoThuoc lt " +
//                     "JOIN Thuoc t ON lt.MaThuoc = t.MaThuoc " +
//                     "WHERE lt.SoLuongTon > 0 " + // Chỉ giữ lại điều kiện còn hàng
//                     "ORDER BY lt.HSD ASC";
//
//        try (Connection conn = getConnection();
//             PreparedStatement st = conn.prepareStatement(sql);
//             ResultSet rs = st.executeQuery()) {
//
//            while (rs.next()) {
//                Batch batch = new Batch();
//                batch.setBatchId(rs.getString("MaLo"));
//                batch.setProductId(rs.getString("MaThuoc"));
//                batch.setQuantity(rs.getInt("SoLuongTon"));
//                batch.setImportPrice(rs.getBigDecimal("GiaNhap"));
//                batch.setSalePrice(rs.getBigDecimal("GiaBan"));
//                batch.setExpiryDate(rs.getDate("HSD"));
//                batch.setProductName(rs.getString("TenThuoc"));
//                batch.setBaseUnit(rs.getString("DonViCoBan"));
//                batch.setUnit(rs.getString("DonViLon"));
//               // batch.setConversionRate(rs.getInt("TyLeQuyDoi"));
//               batch.setConversionRate(String.valueOf(rs.getInt("TyLeQuyDoi"))); 
//               list.add(batch);
//            }
//        } catch (Exception e) {
//            System.out.println("Error in BatchDAO.getActiveBatchesOrderByExpiry: " + e.getMessage());
//            e.printStackTrace();
//        }
//        return list;
//    }
public List<Batch> getActiveBatchesOrderByExpiry() {
    List<Batch> list = new ArrayList<>();
    // Truy vấn giữ nguyên như cũ của bạn
    String sql = "SELECT lt.MaLo, lt.MaThuoc, lt.SoLuongTon, lt.GiaNhap, lt.GiaBan, lt.HSD, " +
                 "t.TenThuoc, t.DonViCoBan, t.DonViLon, t.TyLeQuyDoi " +
                 "FROM LoThuoc lt " +
                 "JOIN Thuoc t ON lt.MaThuoc = t.MaThuoc " +
                 "WHERE lt.SoLuongTon > 0 ORDER BY lt.HSD ASC";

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
            
            int quyDoi = rs.getInt("TyLeQuyDoi");
            batch.setConversionRate(String.valueOf(quyDoi));

            BigDecimal giaBanGoc = rs.getBigDecimal("GiaBan");
            
            // LOGIC THEO YÊU CẦU: Nếu đơn vị nhỏ là "ml" -> Lấy giá đơn vị lớn. Ngược lại lấy giá đơn vị nhỏ.
            if (batch.getBaseUnit() != null && batch.getBaseUnit().equalsIgnoreCase("ml")) {
                batch.setSalePrice(giaBanGoc); // Giữ nguyên giá (thường là giá Lọ/Chai)
            } else {
                // Kiểm tra quyDoi > 0 để tránh lỗi chia cho 0 (Divide by zero)
                if (quyDoi > 0 && giaBanGoc != null) {
                    batch.setSalePrice(giaBanGoc.divide(new BigDecimal(quyDoi), 2, java.math.RoundingMode.HALF_UP));
                } else {
                    batch.setSalePrice(giaBanGoc); // Trả về giá gốc nếu không quy đổi được
                }
            }
            list.add(batch);
        }
    } catch (Exception e) {
        // Log lỗi chi tiết để bạn kiểm tra nếu vẫn không hiện
        System.err.println("Lỗi BatchDAO: " + e.getMessage());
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
            e.printStackTrace();
            return false;
        }
    }
}