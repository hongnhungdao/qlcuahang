package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Promotion;

public class PromotionDAO {
    
    // 1. Lấy danh sách tất cả khuyến mãi (Có JOIN tên nhân viên)
    public List<Promotion> getAllPromotions() {
        List<Promotion> list = new ArrayList<>();
        String sql = "SELECT km.*, nv.HoTen FROM khuyenmai km "
                   + "LEFT JOIN nhanvien nv ON km.MaNV = nv.MaNV "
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
                
                String tenNV = rs.getString("HoTen");
                p.setEmployeeName(tenNV != null ? tenNV : "Admin/Không rõ"); 
                
                list.add(p);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 2. Thêm khuyến mãi mới (Lưu MaNV)
    public void addPromotion(Promotion p) {
        String sql = "INSERT INTO khuyenmai (TenChuongTrinh, HangThanhVien, NgayBatDau, NgayKetThuc, MoTaQuaTang, MaNV) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getPromoName());
            ps.setString(2, p.getTargetLevel());
            ps.setDate(3, p.getStartDate());
            ps.setDate(4, p.getEndDate());
            ps.setString(5, p.getGiftDescription());
            ps.setString(6, p.getEmployeeId()); 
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

    // 4. Tìm quà tặng dựa trên hạng khách hàng và ngày hiện tại
    public String getGiftByMemberLevel(String memberLevel) {
        String gift = "";
        String sql = "SELECT MoTaQuaTang FROM khuyenmai "
                   + "WHERE TrangThai = 1 "
                   + "AND TRIM(HangThanhVien) = TRIM(?) "
                   + "AND CURDATE() BETWEEN NgayBatDau AND NgayKetThuc LIMIT 1";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, memberLevel); 
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                gift = rs.getString("MoTaQuaTang");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return gift;
    }

    // 5. Tìm chương trình khuyến mãi (Có JOIN tên nhân viên)
    public List<Promotion> searchPromotions(String name, String level) {
        List<Promotion> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT km.*, nv.HoTen FROM khuyenmai km "
                                            + "LEFT JOIN nhanvien nv ON km.MaNV = nv.MaNV WHERE 1=1 ");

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
                
                String tenNV = rs.getString("HoTen");
                p.setEmployeeName(tenNV != null ? tenNV : "Admin/Không rõ");
                
                list.add(p);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 6. Lọc khuyến mãi theo ngày (Có JOIN tên nhân viên)
    public List<Promotion> getPromotionsByDate(String startDate, String endDate) {
        List<Promotion> list = new ArrayList<>();
        String sql = "SELECT km.*, nv.HoTen FROM khuyenmai km "
                   + "LEFT JOIN nhanvien nv ON km.MaNV = nv.MaNV "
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
                
                String tenNV = rs.getString("HoTen");
                p.setEmployeeName(tenNV != null ? tenNV : "Admin/Không rõ");
                
                list.add(p);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    /**
     * Cập nhật thông tin chương trình khuyến mại
     * @param p Đối tượng Promotion chứa dữ liệu mới
     * @return true nếu cập nhật thành công, false nếu thất bại
     */
    public boolean updatePromotion(Promotion p) {
        String sql = "UPDATE KhuyenMai SET TenChuongTrinh = ?, HangThanhVien = ?, NgayBatDau = ?, "
                   + "NgayKetThuc = ?, MoTaQuaTang = ?, TrangThai = ?, MaNV = ? "
                   + "WHERE MaKhuyenMai = ?";
        
        // Gọi DB.getConnection() trực tiếp trong khối try-with-resources
        try (java.sql.Connection conn = DB.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, p.getPromoName());
            ps.setString(2, p.getTargetLevel());
            ps.setDate(3, p.getStartDate()); 
            ps.setDate(4, p.getEndDate());
            ps.setString(5, p.getGiftDescription());
            ps.setInt(6, p.isActive() ? 1 : 0); 
            ps.setString(7, p.getEmployeeId());
            ps.setInt(8, p.getPromoId());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (java.sql.SQLException e) {
            System.out.println("Lỗi SQL khi cập nhật khuyến mại: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Lỗi hệ thống khi cập nhật khuyến mại: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    /**
     * Tìm kiếm và lọc khuyến mại kết hợp (Theo tên và/hoặc Theo ngày)
     */
    public List<Promotion> searchPromotions(String searchName, String startDate, String endDate) {
        List<Promotion> list = new java.util.ArrayList<>();
        
        // Dùng StringBuilder để cộng chuỗi SQL tùy theo điều kiện nhập vào
        StringBuilder sql = new StringBuilder("SELECT * FROM KhuyenMai WHERE 1=1 ");
        
        // Nếu có nhập tên để tìm kiếm
        if (searchName != null && !searchName.trim().isEmpty()) {
            sql.append(" AND TenChuongTrinh LIKE ? ");
        }
        // Nếu có chọn ngày để lọc
        if (startDate != null && !startDate.trim().isEmpty() && endDate != null && !endDate.trim().isEmpty()) {
            sql.append(" AND NgayBatDau >= ? AND NgayKetThuc <= ? ");
        }
        
        // Sắp xếp ưu tiên hiển thị cái mới nhất lên đầu
        sql.append(" ORDER BY MaKhuyenMai DESC");

        try (java.sql.Connection conn = DB.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1; // Biến đếm vị trí tham số dấu hỏi (?)
            
            if (searchName != null && !searchName.trim().isEmpty()) {
                // Thêm dấu % vào 2 đầu để tìm kiếm gần đúng (chứa từ khóa)
                ps.setString(paramIndex++, "%" + searchName.trim() + "%");
            }
            if (startDate != null && !startDate.trim().isEmpty() && endDate != null && !endDate.trim().isEmpty()) {
                ps.setDate(paramIndex++, java.sql.Date.valueOf(startDate));
                ps.setDate(paramIndex++, java.sql.Date.valueOf(endDate));
            }
            
            java.sql.ResultSet rs = ps.executeQuery();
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
                
                list.add(p);
            }
        } catch (Exception e) {
            System.out.println("Lỗi khi tìm kiếm khuyến mại: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
}