package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Order;
import model.OrderDetail;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
public class OrderDAO {

    /**
     * 1. Lưu hóa đơn mới và chi tiết hóa đơn vào Database
     */
    public boolean insertOrder(String maHD, String maNV, String maKH, double total, List<OrderDetail> details, Timestamp ngayBan) {
        Connection conn = null;
        try {
            conn = DB.getConnection();
            conn.setAutoCommit(false); // Bắt đầu chuỗi thao tác an toàn

            // 1. Lưu Hóa đơn
            String sqlHD = "INSERT INTO hoadon (MaHD, MaNV, MaKH, NgayBan, TongTien) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psHD = conn.prepareStatement(sqlHD)) {
                psHD.setString(1, maHD);
                psHD.setString(2, maNV);
                psHD.setString(3, maKH);
                psHD.setTimestamp(4, ngayBan);
                psHD.setDouble(5, total);
                psHD.executeUpdate();
            }

            // 2. Lưu Chi tiết & Trừ kho
            String sqlCT = "INSERT INTO chitiethoadon (MaHD, MaThuoc, MaLo, DonViTinh, SoLuongBan, GiaBan, ThanhTien) VALUES (?, ?, ?, ?, ?, ?, ?)";
            String sqlStock = "UPDATE lothuoc SET SoLuongTon = SoLuongTon - ? WHERE MaLo = ? AND MaThuoc = ?";

            for (OrderDetail d : details) {
                try (PreparedStatement psCT = conn.prepareStatement(sqlCT)) {
                    psCT.setString(1, maHD);
                    psCT.setString(2, d.getProductId());
                    psCT.setString(3, (d.getBatchId() != null && !d.getBatchId().isEmpty()) ? d.getBatchId() : "L001");
                    psCT.setString(4, d.getUnit());
                    psCT.setInt(5, d.getQuantity());
                    psCT.setDouble(6, d.getPrice());
                    psCT.setDouble(7, d.getTotalPrice());
                    psCT.executeUpdate();
                }
                try (PreparedStatement psStock = conn.prepareStatement(sqlStock)) {
                    psStock.setInt(1, d.getQuantity());
                    psStock.setString(2, (d.getBatchId() != null && !d.getBatchId().isEmpty()) ? d.getBatchId() : "L001");
                    psStock.setString(3, d.getProductId());
                    psStock.executeUpdate();
                }
            }

            // 3. CẬP NHẬT KHACHHANG 
            String sqlUpdateKH = "UPDATE khachhang SET TongChiTieu = TongChiTieu + ?, DiemXepHang = DiemXepHang + ? WHERE MaKH = ?";
            try (PreparedStatement psKH = conn.prepareStatement(sqlUpdateKH)) {
                psKH.setDouble(1, total);
                psKH.setDouble(2, total); // Giả sử 1đ = 1 điểm xếp hạng
                psKH.setString(3, maKH);
                psKH.executeUpdate();
            }

            conn.commit(); // CHỐT DỮ LIỆU XUỐNG CSDL
            return true;
        } catch (Exception e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) {}
        }
    }

    /**
     * 2. Lấy thông tin 1 hóa đơn theo Mã HD 
     */
    public Order getOrderByMaHD(String maHD) {
        String sql = "SELECT h.*, k.HoTen FROM hoadon h " +
                     "JOIN khachhang k ON h.MaKH = k.MaKH WHERE h.MaHD = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order o = new Order();
                    o.setOrderId(rs.getString("MaHD"));
                    o.setOrderDate(rs.getTimestamp("NgayBan"));
                    o.setCustomerId(rs.getString("MaKH"));
                    o.setCustomerName(rs.getString("HoTen")); 
                    o.setTotalAmount(rs.getDouble("TongTien"));
                    return o;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 3. Lấy chi tiết hóa đơn 
     */
    public List<OrderDetail> getDetailsByMaHD(String maHD) {
        List<OrderDetail> list = new ArrayList<>();
        String sql = "SELECT ct.*, t.TenThuoc FROM chitiethoadon ct " +
                     "JOIN thuoc t ON ct.MaThuoc = t.MaThuoc WHERE ct.MaHD = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderDetail d = new OrderDetail();
                d.setProductName(rs.getString("TenThuoc"));
                d.setUnit(rs.getString("DonViTinh"));
                d.setQuantity(rs.getInt("SoLuongBan"));
                d.setPrice(rs.getDouble("GiaBan"));
                d.setTotalPrice(rs.getDouble("ThanhTien"));
                list.add(d);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 4. Lấy lịch sử đơn hàng theo khoảng thời gian
     */
    public List<Order> getOrderHistory(String startDate, String endDate) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT h.*, k.HoTen FROM hoadon h " +
                     "JOIN khachhang k ON h.MaKH = k.MaKH " +
                     "WHERE h.NgayBan BETWEEN ? AND ? " +
                     "ORDER BY h.NgayBan DESC";
        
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
                    o.setTotalAmount(rs.getDouble("TongTien"));
                    list.add(o);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public String generateNewMaHD() {
        // 1. Lấy thời gian hiện tại của hệ thống
        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        // 2. Định dạng theo: Năm(2 số) + Tháng + Ngày + Giờ + Phút + Giây
        java.time.format.DateTimeFormatter formatter = 
                java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmss");

        // 3. Kết hợp chữ HD với chuỗi thời gian đã định dạng
        return "HD" + now.format(formatter); 
    }

}