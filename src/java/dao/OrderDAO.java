package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Order;
import model.OrderDetail;

public class OrderDAO {

    /**
     * 1. LƯU HÓA ĐƠN (SỬA LỖI MẤT DỮ LIỆU)
     * Dùng setAutoCommit(true) để dữ liệu ghi xuống XAMPP ngay lập tức
     */
    public boolean insertOrder(String maHD, String maNV, String maKH, double total, List<OrderDetail> details, Timestamp ngayBan, String promoGift) {
        Connection conn = null;
        try {
            conn = DB.getConnection();
            if (conn == null) return false;
            
            conn.setAutoCommit(true); 

            // Bước A: Lưu Hóa đơn tổng
            String sqlHD = "INSERT INTO hoadon (MaHD, MaNV, MaKH, NgayBan, TongTien, QuaTang) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psHD = conn.prepareStatement(sqlHD)) {
                psHD.setString(1, maHD);
                psHD.setString(2, maNV);
                psHD.setString(3, maKH);
                psHD.setTimestamp(4, ngayBan);
                psHD.setDouble(5, total);
                psHD.setString(6, promoGift); 
                psHD.executeUpdate(); 
            }

            // Bước B: Lưu Chi tiết & Trừ kho
            String sqlCT = "INSERT INTO chitiethoadon (MaHD, MaThuoc, MaLo, DonViTinh, SoLuongBan, GiaBan, ThanhTien) VALUES (?, ?, ?, ?, ?, ?, ?)";
            String sqlStock = "UPDATE lothuoc SET SoLuongTon = SoLuongTon - ? WHERE MaLo = ? AND MaThuoc = ?";

            try (PreparedStatement psCT = conn.prepareStatement(sqlCT);
                 PreparedStatement psStock = conn.prepareStatement(sqlStock)) {
                
                for (OrderDetail d : details) {
                    psCT.setString(1, maHD);
                    psCT.setString(2, d.getProductId());
                    String batch = (d.getBatchId() != null && !d.getBatchId().isEmpty()) ? d.getBatchId() : "L001";
                    psCT.setString(3, batch);
                    psCT.setString(4, d.getUnit());
                    psCT.setInt(5, d.getQuantity()); 
                    psCT.setDouble(6, d.getPrice());
                    psCT.setDouble(7, d.getTotalPrice());
                    psCT.executeUpdate();

                    psStock.setInt(1, d.getQuantity());
                    psStock.setString(2, batch);
                    psStock.setString(3, d.getProductId());
                    psStock.executeUpdate();
                }
            }

            // Bước C: Cập nhật khách hàng
            String sqlUpdateKH = "UPDATE khachhang SET TongChiTieu = TongChiTieu + ?, DiemXepHang = DiemXepHang + ? WHERE MaKH = ?";
            try (PreparedStatement psKH = conn.prepareStatement(sqlUpdateKH)) {
                psKH.setDouble(1, total);
                psKH.setDouble(2, total); 
                psKH.setString(3, maKH);
                psKH.executeUpdate();
            }

            System.out.println(">>> SUCCESS: Da luu vinh vien " + maHD);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    /**
     * 2. LẤY THÔNG TIN HÓA ĐƠN
     */
    public Order getOrderByMaHD(String maHD) {
        // Truy vấn lấy cả thông tin khách hàng và quà tặng từ bảng hoadon
        String sql = "SELECT h.*, k.HoTen FROM hoadon h JOIN khachhang k ON h.MaKH = k.MaKH WHERE h.MaHD = ?";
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
                    o.setpromoGift(rs.getString("QuaTang")); 
                    return o;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    /**
     * 3. LẤY CHI TIẾT HÓA ĐƠN (Hàm này giúp hết gạch đỏ bên Servlet)
     */
    public List<OrderDetail> getDetailsByMaHD(String maHD) {
        List<OrderDetail> list = new ArrayList<>();
        String sql = "SELECT ct.*, t.TenThuoc FROM chitiethoadon ct JOIN thuoc t ON ct.MaThuoc = t.MaThuoc WHERE ct.MaHD = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderDetail d = new OrderDetail();
                    d.setProductName(rs.getString("TenThuoc"));
                    d.setUnit(rs.getString("DonViTinh"));
                    d.setQuantity(rs.getInt("SoLuongBan"));
                    d.setPrice(rs.getDouble("GiaBan"));
                    d.setTotalPrice(rs.getDouble("ThanhTien"));
                    list.add(d);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * 4. LẤY LỊCH SỬ GIAO DỊCH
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
                    o.setTotalAmount(rs.getDouble("TongTien"));
                    o.setpromoGift(rs.getString("QuaTang")); 
                    list.add(o);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * 5. SINH MÃ HÓA ĐƠN
     */
    public String generateNewMaHD() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmss");
        return "HD" + now.format(formatter); 
    }
}