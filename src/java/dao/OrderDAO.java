package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Order;
import model.OrderDetail;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderDAO {

    /**
     * 1. LƯU HÓA ĐƠN: Bao gồm lưu Master, chi tiết và cập nhật kho 2 lớp (Lô & Tổng)
     */
    public boolean insertOrder(Order order, List<OrderDetail> details, String employeeId) {
        Connection conn = null;
        try {
            conn = DB.getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            // 1. Chèn vào bảng hoadon
            String sqlOrder = "INSERT INTO hoadon (MaHD, MaNV, MaKH, NgayBan, TongTien, QuaTang,PhuongThucTT) VALUES (?,?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psOrder = conn.prepareStatement(sqlOrder)) {
                psOrder.setString(1, order.getOrderId());
                psOrder.setString(2, employeeId);
                psOrder.setString(3, order.getCustomerId());
                psOrder.setTimestamp(4, order.getOrderDate());
                psOrder.setBigDecimal(5, order.getTotalAmount());
                psOrder.setString(6, order.getpromoGift());
                psOrder.setString(7, order.getPaymentMethod());
                psOrder.executeUpdate();
            }

            // 2. Các câu lệnh SQL phục vụ chi tiết và trừ kho
            String sqlInsertDetail = "INSERT INTO chitiethoadon (MaHD, MaThuoc, MaLo, DonViTinh, SoLuongBan, GiaBan, ThanhTien) VALUES (?, ?, ?, ?, ?, ?, ?)";
            String sqlUpdateBatchStock = "UPDATE lothuoc SET SoLuongTon = SoLuongTon - ? WHERE MaLo = ? AND MaThuoc = ?";
            String sqlGetConversion = "SELECT DonViCoBan, TyLeQuyDoi FROM thuoc WHERE MaThuoc = ?";

            try (PreparedStatement psDetail = conn.prepareStatement(sqlInsertDetail);
                 PreparedStatement psBatchStock = conn.prepareStatement(sqlUpdateBatchStock);
                 PreparedStatement psGetUnit = conn.prepareStatement(sqlGetConversion)) {

                for (OrderDetail d : details) {
                    String productId = (d.getProductId() != null) ? d.getProductId().trim() : "";
                    String batchId = (d.getBatchId() != null) ? d.getBatchId().trim() : "";
                    if (productId.isEmpty() || batchId.isEmpty()) continue;

                    // --- LOGIC QUY ĐỔI ĐƠN VỊ ĐỂ TRỪ KHO ---
                    int quantityToSubtract = d.getQuantity(); 
                    psGetUnit.setString(1, productId);
                    try (ResultSet rs = psGetUnit.executeQuery()) {
                        if (rs.next()) {
                            String baseUnit = rs.getString("DonViCoBan");
                            int conversionRate = rs.getInt("TyLeQuyDoi");

                            if (baseUnit != null && !baseUnit.equalsIgnoreCase("ml") && !baseUnit.equalsIgnoreCase("ống")) {
                                if (d.getUnit() != null && !d.getUnit().equalsIgnoreCase(baseUnit)) {
                                    if (conversionRate > 0) {
                                        quantityToSubtract = d.getQuantity() * conversionRate;
                                    }
                                }
                            }
                        }
                    }

                    // A. Lưu chi tiết hóa đơn
                    psDetail.setString(1, order.getOrderId());
                    psDetail.setString(2, productId);
                    psDetail.setString(3, batchId);
                    psDetail.setString(4, d.getUnit());
                    psDetail.setInt(5, d.getQuantity());
                    psDetail.setBigDecimal(6, d.getPrice());
                    psDetail.setBigDecimal(7, d.getTotalPrice());
                    psDetail.addBatch();

                    // B. Trừ kho theo Lô thực tế
                    psBatchStock.setInt(1, quantityToSubtract);
                    psBatchStock.setString(2, batchId);
                    psBatchStock.setString(3, productId);
                    psBatchStock.addBatch();
                }

                psDetail.executeBatch();
                psBatchStock.executeBatch();
            }
            CustomerDAO custDAO = new CustomerDAO();
            custDAO.autoCheckAndUpdateRank(conn, order.getCustomerId(), order.getTotalAmount());
            conn.commit(); // Thành công
            return true;

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            System.err.println("Lỗi tại OrderDAO.insertOrder: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    /**
     * 2. LẤY THÔNG TIN HÓA ĐƠN (Đã fix lỗi dấu cách và ép kiểu tránh lỗi bảng mã Collation)
     */
    public Order getOrderById(String orderId) {
        if (orderId != null) orderId = orderId.trim(); // Loại bỏ khoảng trắng ngầm

        String sql = "SELECT h.*, k.HoTen as TenKH, n.HoTen as TenNV " +
                     "FROM hoadon h " +
                     "LEFT JOIN khachhang k ON h.MaKH = k.MaKH " +
                     "LEFT JOIN nhanvien n ON CAST(h.MaNV AS CHAR) = CAST(n.MaNV AS CHAR) " + // Trị dứt điểm lỗi lệch Collation
                     "WHERE h.MaHD = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order o = new Order();
                    o.setOrderId(rs.getString("MaHD"));
                    o.setOrderDate(rs.getTimestamp("NgayBan"));
                    o.setTotalAmount(rs.getBigDecimal("TongTien"));
                    o.setpromoGift(rs.getString("QuaTang"));
                    o.setCustomerName(rs.getString("TenKH")); 
                    o.setEmployeeName(rs.getString("TenNV"));
                    o.setCustomerId(rs.getString("MaKH"));
                    o.setPaymentMethod(rs.getString("PhuongThucTT"));
                    return o;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    /**
     * 3. LẤY CHI TIẾT CÁC MẶT HÀNG TRONG HÓA ĐƠN
     */
    public List<OrderDetail> getDetailsByOrderId(String orderId) {
        if (orderId != null) orderId = orderId.trim(); // Loại bỏ khoảng trắng ngầm
        
        List<OrderDetail> list = new ArrayList<>();
        String sql = "SELECT ct.*, t.TenThuoc FROM chitiethoadon ct " +
                     "JOIN thuoc t ON ct.MaThuoc = t.MaThuoc WHERE ct.MaHD = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderDetail d = new OrderDetail();
                    d.setProductId(rs.getString("MaThuoc"));
                    d.setProductName(rs.getString("TenThuoc"));
                    d.setUnit(rs.getString("DonViTinh"));
                    d.setBatchId(rs.getString("MaLo"));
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
     * 4. TRA CỨU LỊCH SỬ HÓA ĐƠN THEO KHOẢNG NGÀY (Sửa thành LEFT JOIN để không mất "Khách lẻ")
     */
    public List<Order> getOrderHistory(String startDate, String endDate) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT h.*, k.HoTen FROM hoadon h " +
                     "LEFT JOIN khachhang k ON h.MaKH = k.MaKH " + // Đổi thành LEFT JOIN
                     "WHERE h.NgayBan BETWEEN ? AND ? " +
                     "ORDER BY h.NgayBan DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Đảm bảo lấy đủ dữ liệu từ 00:00:00 đến 23:59:59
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
     * 5. SINH MÃ HÓA ĐƠN TỰ ĐỘNG (Dựa trên thời gian thực)
     */
    public String generateNewOrderId() {
        return "HD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
}