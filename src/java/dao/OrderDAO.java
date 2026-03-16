

package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Order;
import model.OrderDetail;
import java.math.BigDecimal;

public class OrderDAO {

    /**
     * 1. LƯU HÓA ĐƠN (Gồm Hóa đơn, Chi tiết và Trừ kho)
     */
    public boolean insertOrder(Order order, List<OrderDetail> details, String employeeId) {
        Connection conn = null;
        try {
            conn = DB.getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            // 1. Chèn vào bảng hoadon
            String sqlOrder = "INSERT INTO hoadon (MaHD, MaNV, MaKH, NgayBan, TongTien, QuaTang) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psHD = conn.prepareStatement(sqlOrder)) {
                psHD.setString(1, order.getOrderId());
                psHD.setString(2, employeeId);
                psHD.setString(3, order.getCustomerId());
                psHD.setTimestamp(4, order.getOrderDate());
                psHD.setBigDecimal(5, order.getTotalAmount());
                psHD.setString(6, order.getpromoGift());
                psHD.executeUpdate();
            }

            // 2. Chuẩn bị SQL cho Chi tiết và Trừ kho
            String sqlDetail = "INSERT INTO chitiethoadon (MaHD, MaThuoc, MaLo, DonViTinh, SoLuongBan, GiaBan, ThanhTien) VALUES (?, ?, ?, ?, ?, ?, ?)";
            String sqlUpdateStock = "UPDATE lothuoc SET SoLuongTon = SoLuongTon - ? WHERE MaLo = ? AND MaThuoc = ?";

            try (PreparedStatement psDT = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStock = conn.prepareStatement(sqlUpdateStock)) {
                
                for (OrderDetail d : details) {
                    // Kiểm tra null để tránh lỗi NullPointerException khi .trim()
                    String productId = (d.getProductId() != null) ? d.getProductId().trim() : "";
                    String batchId = (d.getBatchId() != null) ? d.getBatchId().trim() : "";

                    if (productId.isEmpty() || batchId.isEmpty()) continue;

                    // Thêm vào Batch Chi tiết hóa đơn
                    psDT.setString(1, order.getOrderId());
                    psDT.setString(2, productId);
                    psDT.setString(3, batchId);
                    psDT.setString(4, d.getUnit());
                    psDT.setInt(5, d.getQuantity());
                    psDT.setBigDecimal(6, d.getPrice());
                    psDT.setBigDecimal(7, d.getTotalPrice());
                    psDT.addBatch();

                    // Thêm vào Batch Cập nhật kho (Khớp: SoLuongTon - ? WHERE MaLo = ? AND MaThuoc = ?)
                    psStock.setInt(1, d.getQuantity());
                    psStock.setString(2, batchId);
                    psStock.setString(3, productId);
                    psStock.addBatch();
                    
                }

                // Thực thi hàng loạt
                int[] detailResults = psDT.executeBatch();
                int[] stockResults = psStock.executeBatch();

            }

            conn.commit(); // Lưu tất cả thay đổi vào DB
            System.out.println("SUCCESS: Luu hoa don " + order.getOrderId() + " thanh cong!");
            return true;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Nếu lỗi bất kỳ bước nào, thu hồi lại toàn bộ
                    System.err.println("ROLLBACK: Da thu hoi du lieu do co loi xay ra!");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    /**
     * 2. LẤY THÔNG TIN HÓA ĐƠN THEO ID
     */

    public Order getOrderById(String orderId) {
        // Logic: Join bảng hoadon với khachhang và nhanvien để lấy tên thay vì chỉ lấy mã
        String sql = "SELECT h.*, k.HoTen as TenKH, n.HoTen as TenNV " +
                     "FROM hoadon h " +
                     "LEFT JOIN khachhang k ON h.MaKH = k.MaKH " +
                     "LEFT JOIN nhanvien n ON h.MaNV = n.MaNV " +
                     "WHERE h.MaHD = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Order o = new Order();
                o.setOrderId(rs.getString("MaHD"));
                o.setOrderDate(rs.getTimestamp("NgayBan"));
                o.setTotalAmount(rs.getBigDecimal("TongTien"));
                o.setpromoGift(rs.getString("QuaTang"));
                // Gán tên thay vì gán mã
                o.setCustomerName(rs.getString("TenKH")); 
                o.setEmployeeName(rs.getString("TenNV"));
                return o;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
    /**
     * 3. LẤY DANH SÁCH CHI TIẾT CỦA MỘT HÓA ĐƠN
     */
    public List<OrderDetail> getDetailsByOrderId(String orderId) {
        List<OrderDetail> list = new ArrayList<>();
        String sql = "SELECT ct.*, t.TenThuoc FROM chitiethoadon ct JOIN thuoc t ON ct.MaThuoc = t.MaThuoc WHERE ct.MaHD = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderDetail d = new OrderDetail();
                    d.setProductId(rs.getString("MaThuoc")); // Gán lại để hiển thị nếu cần
                    d.setProductName(rs.getString("TenThuoc"));
                    d.setUnit(rs.getString("DonViTinh"));
                    d.setQuantity(rs.getInt("SoLuongBan"));
                    d.setPrice(rs.getBigDecimal("GiaBan"));
                    d.setTotalPrice(rs.getBigDecimal("ThanhTien"));
                    list.add(d);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * 4. LẤY LỊCH SỬ HÓA ĐƠN THEO NGÀY
     */
    public List<Order> getOrderHistory(String startDate, String endDate) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT h.*, k.HoTen FROM hoadon h JOIN khachhang k ON h.MaKH = k.MaKH " +
                     "WHERE h.NgayBan BETWEEN ? AND ? ORDER BY h.NgayBan DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, startDate + " 00:00:00");
            ps.setString(2, endDate + " 23:59:59");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order();
                    o.setOrderId(rs.getString("MaHD"));
                    o.setOrderDate(rs.getTimestamp("NgayBan"));
                    o.setCustomerId(rs.getString("MaKH"));
                    o.setCustomerName(rs.getString("HoTen"));
                    o.setTotalAmount(rs.getBigDecimal("TongTien"));
                    o.setpromoGift(rs.getString("QuaTang"));
                    list.add(o);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * 5. SINH MÃ HÓA ĐƠN TỰ ĐỘNG
     */
    public String generateNewOrderId() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "HD" + now.format(formatter);
    }
}