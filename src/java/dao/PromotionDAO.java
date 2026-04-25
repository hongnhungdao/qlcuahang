package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Promotion;
import java.math.BigDecimal;

public class PromotionDAO {

    // 1. Lấy danh sách tất cả khuyến mãi (Đã fix lỗi Collation)
    public List<Promotion> getAllPromotions() {
        List<Promotion> list = new ArrayList<>();
        String sql = "SELECT km.*, nv.HoTen AS TenNhanVien FROM khuyenmai km "
                   + "LEFT JOIN nhanvien nv ON CAST(km.MaNV AS CHAR) = CAST(nv.MaNV AS CHAR) "
                   + "ORDER BY km.MaKhuyenMai DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Promotion p = new Promotion();
                p.setPromoId(rs.getInt("MaKhuyenMai"));
                p.setPromoName(rs.getString("TenChuongTrinh"));
                p.setTargetLevel(rs.getString("HangThanhVien"));
                p.setStartDate(rs.getDate("NgayBatDau"));
                p.setEndDate(rs.getDate("NgayKetThuc"));
                p.setGiftDescription(rs.getString("MoTaQuaTang"));
                p.setActive(rs.getBoolean("TrangThai"));
                p.setEmployeeId(rs.getString("MaNV"));
                
                p.setMinAmount(rs.getBigDecimal("SoTienToiThieu"));
                p.setDiscountPercent(rs.getInt("PhanTramGiam"));
                
                // Lấy tên nhân viên
                String tenNV = rs.getString("TenNhanVien");
                p.setEmployeeName(tenNV != null ? tenNV : "Admin/Không rõ"); 
                
                list.add(p);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 2. Thêm khuyến mãi mới
    public void addPromotion(Promotion p) {
        String sql = "INSERT INTO khuyenmai (TenChuongTrinh, HangThanhVien, NgayBatDau, NgayKetThuc, MoTaQuaTang, MaNV, SoTienToiThieu, PhanTramGiam) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getPromoName());
            ps.setString(2, p.getTargetLevel());
            ps.setDate(3, p.getStartDate());
            ps.setDate(4, p.getEndDate());
            ps.setString(5, p.getGiftDescription());
            ps.setString(6, p.getEmployeeId()); 
            ps.setBigDecimal(7, p.getMinAmount());
            ps.setInt(8, p.getDiscountPercent());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // 3. Xóa khuyến mãi
    public void deletePromotion(int id) {
        String sql = "DELETE FROM khuyenmai WHERE MaKhuyenMai = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // 4. LẤY DANH SÁCH KM KHẢ THI
    public List<Promotion> getAvailablePromotions(String memberLevel) {
        List<Promotion> list = new ArrayList<>();
        String sql = "SELECT * FROM khuyenmai "
                   + "WHERE TrangThai = 1 "
                   + "AND (TRIM(HangThanhVien) = TRIM(?) OR HangThanhVien = N'Tất cả') "
                   + "AND CURDATE() BETWEEN NgayBatDau AND NgayKetThuc";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberLevel); 
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Promotion p = new Promotion();
                p.setPromoId(rs.getInt("MaKhuyenMai"));
                p.setPromoName(rs.getString("TenChuongTrinh"));
                p.setGiftDescription(rs.getString("MoTaQuaTang"));
                p.setMinAmount(rs.getBigDecimal("SoTienToiThieu"));
                p.setDiscountPercent(rs.getInt("PhanTramGiam"));
                list.add(p);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 5. Tìm kiếm khuyến mãi (Đã fix lỗi Collation)
    public List<Promotion> searchPromotions(String name, String level) {
        List<Promotion> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT km.*, nv.HoTen AS TenNhanVien FROM khuyenmai km "
                                            + "LEFT JOIN nhanvien nv ON CAST(km.MaNV AS CHAR) = CAST(nv.MaNV AS CHAR) WHERE 1=1 ");

        if (name != null && !name.isEmpty()) {
            sql.append("AND km.TenChuongTrinh LIKE ? ");
        }
        if (level != null && !level.isEmpty()) {
            sql.append("AND km.HangThanhVien = ? ");
        }
        sql.append("ORDER BY km.NgayBatDau DESC");

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            if (name != null && !name.isEmpty()) {
                ps.setString(paramIndex++, "%" + name + "%");
            }
            if (level != null && !level.isEmpty()) {
                ps.setString(paramIndex++, level);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Promotion p = new Promotion();
                p.setPromoId(rs.getInt("MaKhuyenMai"));
                p.setPromoName(rs.getString("TenChuongTrinh"));
                p.setTargetLevel(rs.getString("HangThanhVien"));
                p.setStartDate(rs.getDate("NgayBatDau"));
                p.setEndDate(rs.getDate("NgayKetThuc"));
                p.setGiftDescription(rs.getString("MoTaQuaTang"));
                p.setEmployeeId(rs.getString("MaNV"));
                p.setActive(rs.getBoolean("TrangThai"));
                p.setMinAmount(rs.getBigDecimal("SoTienToiThieu"));
                p.setDiscountPercent(rs.getInt("PhanTramGiam"));
                
                String tenNV = rs.getString("TenNhanVien");
                p.setEmployeeName(tenNV != null ? tenNV : "Admin/Không rõ");
                list.add(p);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 6. Lọc khuyến mãi theo ngày (Đã fix lỗi Collation)
    public List<Promotion> getPromotionsByDate(String startDate, String endDate) {
        List<Promotion> list = new ArrayList<>();
        String sql = "SELECT km.*, nv.HoTen AS TenNhanVien FROM khuyenmai km "
                   + "LEFT JOIN nhanvien nv ON CAST(km.MaNV AS CHAR) = CAST(nv.MaNV AS CHAR) "
                   + "WHERE km.NgayBatDau >= ? AND km.NgayKetThuc <= ? ORDER BY km.NgayBatDau DESC";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, startDate);
            ps.setString(2, endDate);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Promotion p = new Promotion();
                p.setPromoId(rs.getInt("MaKhuyenMai"));
                p.setPromoName(rs.getString("TenChuongTrinh"));
                p.setTargetLevel(rs.getString("HangThanhVien"));
                p.setStartDate(rs.getDate("NgayBatDau"));
                p.setEndDate(rs.getDate("NgayKetThuc"));
                p.setGiftDescription(rs.getString("MoTaQuaTang"));
                p.setEmployeeId(rs.getString("MaNV"));
                p.setActive(rs.getBoolean("TrangThai")); 
                p.setMinAmount(rs.getBigDecimal("SoTienToiThieu"));
                p.setDiscountPercent(rs.getInt("PhanTramGiam"));
                
                String tenNV = rs.getString("TenNhanVien");
                p.setEmployeeName(tenNV != null ? tenNV : "Admin/Không rõ");
                
                list.add(p);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 7. Cập nhật
    public boolean updatePromotion(Promotion p) {
        String sql = "UPDATE khuyenmai SET TenChuongTrinh = ?, HangThanhVien = ?, NgayBatDau = ?, "
                   + "NgayKetThuc = ?, MoTaQuaTang = ?, TrangThai = ?, MaNV = ?, SoTienToiThieu = ?, PhanTramGiam = ? "
                   + "WHERE MaKhuyenMai = ?";
        
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, p.getPromoName());
            ps.setString(2, p.getTargetLevel());
            ps.setDate(3, p.getStartDate()); 
            ps.setDate(4, p.getEndDate());
            ps.setString(5, p.getGiftDescription());
            ps.setInt(6, p.isActive() ? 1 : 0); 
            ps.setString(7, p.getEmployeeId());
            ps.setBigDecimal(8, p.getMinAmount());
            ps.setInt(9, p.getDiscountPercent());
            ps.setInt(10, p.getPromoId());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 8. Tìm kiếm kết hợp (Hàm được gọi ở Form Quản Lý - Đã fix tổng hợp)
    public List<Promotion> searchPromotions(String searchName, String startDate, String endDate) {
        List<Promotion> list = new ArrayList<>();
        
        StringBuilder sql = new StringBuilder("SELECT km.*, nv.HoTen AS TenNhanVien FROM khuyenmai km "
                                            + "LEFT JOIN nhanvien nv ON CAST(km.MaNV AS CHAR) = CAST(nv.MaNV AS CHAR) WHERE 1=1 ");
        
        if (searchName != null && !searchName.trim().isEmpty()) {
            sql.append(" AND km.TenChuongTrinh LIKE ? ");
        }
        
        // ĐÃ SỬA: Logic lọc giao thời gian chuẩn xác
        if (startDate != null && !startDate.trim().isEmpty() && endDate != null && !endDate.trim().isEmpty()) {
            sql.append(" AND km.NgayBatDau <= ? AND km.NgayKetThuc >= ? ");
        }
        sql.append(" ORDER BY km.MaKhuyenMai DESC");

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            if (searchName != null && !searchName.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + searchName.trim() + "%");
            }
            
            // ĐÃ SỬA: Truyền ngược endDate trước, startDate sau cho đúng công thức
            if (startDate != null && !startDate.trim().isEmpty() && endDate != null && !endDate.trim().isEmpty()) {
                ps.setDate(paramIndex++, java.sql.Date.valueOf(endDate));
                ps.setDate(paramIndex++, java.sql.Date.valueOf(startDate));
            }
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Promotion p = new Promotion();
                p.setPromoId(rs.getInt("MaKhuyenMai"));
                p.setPromoName(rs.getString("TenChuongTrinh"));
                p.setTargetLevel(rs.getString("HangThanhVien"));
                p.setStartDate(rs.getDate("NgayBatDau"));
                p.setEndDate(rs.getDate("NgayKetThuc"));
                p.setGiftDescription(rs.getString("MoTaQuaTang"));
                p.setActive(rs.getInt("TrangThai") == 1);
                p.setEmployeeId(rs.getString("MaNV"));
                p.setMinAmount(rs.getBigDecimal("SoTienToiThieu"));
                p.setDiscountPercent(rs.getInt("PhanTramGiam"));
                
                String tenNV = rs.getString("TenNhanVien");
                p.setEmployeeName(tenNV != null ? tenNV : "Admin/Không rõ");
                
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}