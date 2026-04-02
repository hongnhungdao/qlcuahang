
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Customer;
import java.time.LocalDate;
import java.math.BigDecimal;
import dao.DB; 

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
                c.setTotalPurchase(rs.getBigDecimal("TongChiTieu")); // Đã đổi sang BigDecimal
                c.setYearlyPoints(rs.getBigDecimal("DiemXepHang"));  // Đã đổi sang BigDecimal
                c.setRank(rs.getString("HangThanhVien"));        
                c.setUpdatedYear(rs.getInt("NamCapNhat"));      
                list.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. TỰ ĐỘNG CẬP NHẬT HẠNG (Sử dụng BigDecimal)
//    public void autoCheckAndUpdateRank(String maKH, BigDecimal amount) {
//        if ("KH000".equals(maKH)) return; 
//
//        int currentYear = LocalDate.now().getYear();
//        String sqlSelect = "SELECT DiemXepHang, NamCapNhat FROM khachhang WHERE MaKH = ?";
//        String sqlUpdate = "UPDATE khachhang SET TongChiTieu = TongChiTieu + ?, "
//                         + "DiemXepHang = ?, HangThanhVien = ?, NamCapNhat = ? WHERE MaKH = ?";
//
//        try (Connection conn = DB.getConnection();
//             PreparedStatement psSel = conn.prepareStatement(sqlSelect)) {
//            
//            psSel.setString(1, maKH);
//            ResultSet rs = psSel.executeQuery();
//            
//            if (rs.next()) {
//                BigDecimal currentYearPoints = rs.getBigDecimal("DiemXepHang");
//                int lastUpdateYear = rs.getInt("NamCapNhat");
//
//                // Nếu sang năm mới, reset điểm năm về 0
//                if (currentYear > lastUpdateYear) {
//                    currentYearPoints = BigDecimal.ZERO;
//                }
//
//                // Điểm mới = Điểm cũ + Số tiền vừa mua
//                BigDecimal newYearPoints = currentYearPoints.add(amount);
//                
//                // Logic tính hạng dùng BigDecimal.compareTo
//                // Vàng (>= 7.000.000), Bạc (>= 4.000.000), Đồng (< 4.000.000)
//                String newRank = "Đồng";
//                if (newYearPoints.compareTo(new BigDecimal("7000000")) >= 0) {
//                    newRank = "Vàng";
//                } else if (newYearPoints.compareTo(new BigDecimal("4000000")) >= 0) {
//                    newRank = "Bạc";
//                }
//
//                try (PreparedStatement psUp = conn.prepareStatement(sqlUpdate)) {
//                    psUp.setBigDecimal(1, amount);       
//                    psUp.setBigDecimal(2, newYearPoints); 
//                    psUp.setString(3, newRank);
//                    psUp.setInt(4, currentYear);
//                    psUp.setString(5, maKH);
//                    psUp.executeUpdate();
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
    
    // SỬA ĐỔI: Thêm tham số Connection conn để dùng chung Transaction từ OrderDAO
public void autoCheckAndUpdateRank(Connection conn, String maKH, BigDecimal amount) {
    // 1. Kiểm tra nếu là Khách lẻ (KH000) thì không tích điểm, thoát hàm ngay
    if (maKH == null || "KH000".equals(maKH)) return; 

    int currentYear = LocalDate.now().getYear();
    String sqlSelect = "SELECT DiemXepHang, NamCapNhat FROM khachhang WHERE MaKH = ?";
    String sqlUpdate = "UPDATE khachhang SET TongChiTieu = TongChiTieu + ?, "
                     + "DiemXepHang = ?, HangThanhVien = ?, NamCapNhat = ? WHERE MaKH = ?";

    // KHÔNG dùng try-with-resources cho Connection ở đây vì Connection do bên ngoài truyền vào
    try {
        // A. Lấy dữ liệu điểm hiện tại của khách hàng
        try (PreparedStatement psSel = conn.prepareStatement(sqlSelect)) {
            psSel.setString(1, maKH);
            try (ResultSet rs = psSel.executeQuery()) {
                if (rs.next()) {
                    BigDecimal currentYearPoints = rs.getBigDecimal("DiemXepHang");
                    if (currentYearPoints == null) currentYearPoints = BigDecimal.ZERO;
                    
                    int lastUpdateYear = rs.getInt("NamCapNhat");

                    // B. Nếu sang năm mới, reset điểm xếp hạng về 0 (nhưng Tổng chi tiêu vẫn giữ nguyên)
                    if (currentYear > lastUpdateYear) {
                        currentYearPoints = BigDecimal.ZERO;
                    }

                    // C. Tính toán điểm mới và hạng mới
                    BigDecimal newYearPoints = currentYearPoints.add(amount);
                    
                    String newRank = "Đồng";
                    if (newYearPoints.compareTo(new BigDecimal("7000000")) >= 0) {
                        newRank = "Vàng";
                    } else if (newYearPoints.compareTo(new BigDecimal("4000000")) >= 0) {
                        newRank = "Bạc";
                    }

                    // D. Thực hiện cập nhật vào Database
                    try (PreparedStatement psUp = conn.prepareStatement(sqlUpdate)) {
                        psUp.setBigDecimal(1, amount);       // Cộng thêm vào TongChiTieu
                        psUp.setBigDecimal(2, newYearPoints); // Cập nhật DiemXepHang mới
                        psUp.setString(3, newRank);           // Cập nhật hạng mới
                        psUp.setInt(4, currentYear);          // Cập nhật năm vừa tích điểm
                        psUp.setString(5, maKH);
                        psUp.executeUpdate();
                    }
                }
            }
        }
    } catch (Exception e) {
        System.err.println("Lỗi tại autoCheckAndUpdateRank: " + e.getMessage());
        e.printStackTrace();
    }
}
    

    // 3. Tự động sinh mã KH (Giữ nguyên logic String)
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
        return level;
    }

    // 5. Thêm/Sửa/Xóa (Cập nhật setBigDecimal cho các giá trị khởi tạo)
    public boolean insertCustomer(String customerId, String fullName, String phone) {
        String sql = "INSERT INTO khachhang (MaKH, HoTen, SoDienThoai, HangThanhVien, NamCapNhat, TongChiTieu, DiemXepHang) "
                   + "VALUES (?, ?, ?, 'Đồng', ?, 0, 0)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId);
            ps.setString(2, fullName);
            ps.setString(3, phone);
            ps.setInt(4, LocalDate.now().getYear());
            // Lưu ý: SQL trên dùng giá trị cứng 0 cho tiền, MySQL tự hiểu là 0.00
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

    // Xóa an toàn: Chuyển dữ liệu tiền tệ (BigDecimal) về KH000 trước khi xóa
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

            BigDecimal moneyToMove = BigDecimal.ZERO;
            try (PreparedStatement ps = conn.prepareStatement(sqlGetMoney)) {
                ps.setString(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    moneyToMove = rs.getBigDecimal("TongChiTieu");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlAddMoney)) {
                ps.setBigDecimal(1, moneyToMove); // Dùng setBigDecimal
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