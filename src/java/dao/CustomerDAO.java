
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Customer;
import java.time.LocalDate;
import dao.DB; // Đảm bảo đúng package chứa lớp kết nối DB của bạn

public class CustomerDAO {

    // 1. Lấy danh sách khách hàng (Ẩn khách lẻ KH000 và sắp xếp)
    public List<Customer> getAll() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM khachhang WHERE MaKH != 'KH000' ORDER BY MaKH ASC";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Customer c = new Customer();
                c.setCustomerId(rs.getString("MaKH"));
                c.setFullName(rs.getString("HoTen"));
                c.setPhone(rs.getString("SoDienThoai"));
                c.setAddress("Chưa có địa chỉ");
                c.setTotalPurchase(rs.getDouble("TongChiTieu")); 
                c.setYearlyPoints(rs.getDouble("DiemXepHang"));  
                c.setRank(rs.getString("HangThanhVien"));        
                c.setUpdatedYear(rs.getInt("NamCapNhat"));      
                list.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. TỰ ĐỘNG CẬP NHẬT HẠNG (Nâng cấp logic reset năm mới)
    public void autoCheckAndUpdateRank(String maKH, double amount) {
        if ("KH000".equals(maKH)) return; 

        int currentYear = LocalDate.now().getYear();
        String sqlSelect = "SELECT DiemXepHang, NamCapNhat FROM khachhang WHERE MaKH = ?";
        String sqlUpdate = "UPDATE khachhang SET TongChiTieu = TongChiTieu + ?, "
                         + "DiemXepHang = ?, HangThanhVien = ?, NamCapNhat = ? WHERE MaKH = ?";

        try (Connection conn = DB.getConnection();
             PreparedStatement psSel = conn.prepareStatement(sqlSelect)) {
            
            psSel.setString(1, maKH);
            ResultSet rs = psSel.executeQuery();
            
            if (rs.next()) {
                double currentYearPoints = rs.getDouble("DiemXepHang");
                int lastUpdateYear = rs.getInt("NamCapNhat");

                if (currentYear > lastUpdateYear) {
                    currentYearPoints = 0;
                }

                double newYearPoints = currentYearPoints + amount;
                
                // Logic tính hạng: Vàng (>=7tr), Bạc (>=4tr), Đồng (<4tr)
                // Lưu ý: Tên hạng phải khớp với 'targetLevel' bạn nhập ở trang khuyến mãi (Bac, Vang)
                String newRank = "Đồng";
                if (newYearPoints >= 7000000) newRank = "Vàng";
                else if (newYearPoints >= 4000000) newRank = "Bạc";

                try (PreparedStatement psUp = conn.prepareStatement(sqlUpdate)) {
                    psUp.setDouble(1, amount);       
                    psUp.setDouble(2, newYearPoints); 
                    psUp.setString(3, newRank);
                    psUp.setInt(4, currentYear);
                    psUp.setString(5, maKH);
                    psUp.executeUpdate();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 3. Tự động sinh mã KH
    public String generateNewMaKH() {
        String sql = "SELECT MaKH FROM khachhang WHERE MaKH LIKE 'KH%' AND MaKH != 'KH000' "
                   + "ORDER BY CAST(SUBSTRING(MaKH, 3) AS UNSIGNED) DESC LIMIT 1";
        
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String lastId = rs.getString("MaKH");
                int number = Integer.parseInt(lastId.substring(2));
                return String.format("KH%03d", number + 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "KH001"; 
    }

    // 4. Tìm kiếm khách hàng qua SĐT
    public String getMaKHByPhone(String phone) {
        String sql = "SELECT MaKH FROM khachhang WHERE SoDienThoai = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("MaKH");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // Lấy Tên bằng SĐT
    public String getCustomerNameByPhone(String phone) {
        String name = null;
        String sql = "SELECT HoTen FROM khachhang WHERE SoDienThoai = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    name = rs.getString("HoTen");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return name;
    }

    // --- MỚI: Lấy Hạng thành viên bằng SĐT (Để phục vụ Khuyến mãi) ---
    public String getMemberLevelByPhone(String phone) {
        String level = null;
        String sql = "SELECT HangThanhVien FROM khachhang WHERE SoDienThoai = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    level = rs.getString("HangThanhVien");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return level; // Trả về 'Bac', 'Vang' hoặc 'Đồng'
    }

    // 5. Thêm/Sửa/Xóa
    public boolean insertCustomer(String customerId, String fullName, String phone) {
        String sql = "INSERT INTO khachhang (MaKH, HoTen, SoDienThoai, HangThanhVien, NamCapNhat, TongChiTieu, DiemXepHang) "
                   + "VALUES (?, ?, ?, 'Đồng', ?, 0, 0)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId);
            ps.setString(2, fullName);
            ps.setString(3, phone);
            ps.setInt(4, LocalDate.now().getYear());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Customer c) {
        String sql = "UPDATE khachhang SET HoTen=?, SoDienThoai=? WHERE MaKH=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getCustomerId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // Xóa an toàn: Chuyển dữ liệu liên quan về KH000 trước khi xóa
    public boolean delete(String id) {
        if (id == null || "KH000".equals(id)) return false;

        String sqlGetMoney = "SELECT TongChiTieu FROM khachhang WHERE MaKH = ?";
        String sqlAddMoney = "UPDATE khachhang SET TongChiTieu = TongChiTieu + ? WHERE MaKH = 'KH000'";
        String sqlUpdateHD = "UPDATE hoadon SET MaKH = 'KH000' WHERE MaKH = ?";
        String sqlDeleteKH = "DELETE FROM khachhang WHERE MaKH = ?";

        Connection conn = null;
        try {
            conn = DB.getConnection();
            conn.setAutoCommit(false); 

            double moneyToMove = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlGetMoney)) {
                ps.setString(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) moneyToMove = rs.getDouble("TongChiTieu");
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlAddMoney)) {
                ps.setDouble(1, moneyToMove);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateHD)) {
                ps.setString(1, id);
                ps.executeUpdate();
            }

            int result = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlDeleteKH)) {
                ps.setString(1, id);
                result = ps.executeUpdate();
            }

            conn.commit(); 
            return result > 0;
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) {}
        }
    }
}