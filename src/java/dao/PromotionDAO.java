package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Promotion;
import dao.DB; 

public class PromotionDAO {
    
    // 1. Lấy danh sách tất cả khuyến mãi (Để hiện lên bảng cho nhân viên xem)
    public List<Promotion> getAllPromotions() {
        List<Promotion> list = new ArrayList<>();
        String sql = "SELECT * FROM KhuyenMai ORDER BY MaKhuyenMai DESC";
        try (Connection conn = new DB().getConnection();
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
                p.setCreator(rs.getString("NguoiTao"));
                list.add(p);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 2. Thêm khuyến mãi mới (Nhân viên thực hiện)
    public void addPromotion(Promotion p) {
        String sql = "INSERT INTO KhuyenMai (TenChuongTrinh, HangThanhVien, NgayBatDau, NgayKetThuc, MoTaQuaTang, NguoiTao) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getPromoName());
            ps.setString(2, p.getTargetLevel());
            ps.setDate(3, p.getStartDate());
            ps.setDate(4, p.getEndDate());
            ps.setString(5, p.getGiftDescription());
            ps.setString(6, p.getCreator());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // 3. Xóa khuyến mãi (Nhân viên thực hiện)
    public void deletePromotion(int id) {
        String sql = "DELETE FROM KhuyenMai WHERE MaKhuyenMai = ?";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
    // 4. Tìm quà tặng dựa trên hạng khách hàng và ngày hiện tại
    public String getGiftByMemberLevel(String memberLevel) {
        String gift = "";
        // Sử dụng TRIM để loại bỏ khoảng trắng thừa
        String sql = "SELECT MoTaQuaTang FROM KhuyenMai "
                   + "WHERE TrangThai = 1 "
                   + "AND TRIM(HangThanhVien) = TRIM(?) "
                   + "AND CURDATE() BETWEEN NgayBatDau AND NgayKetThuc LIMIT 1";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, memberLevel); // Lúc này memberLevel truyền vào sẽ là "Bạc"
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                gift = rs.getString("MoTaQuaTang");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return gift;
    }
    //5. Tìm chương trình khuyến mãi
    public List<Promotion> searchPromotions(String name, String level) {
        List<Promotion> list = new ArrayList<>();
        // Sử dụng LIKE để tìm kiếm tương đối và 1=1 để dễ dàng nối chuỗi SQL
        StringBuilder sql = new StringBuilder("SELECT * FROM KhuyenMai WHERE 1=1 ");

        if (name != null && !name.isEmpty()) {
            sql.append("AND TenChuongTrinh LIKE ? ");
        }
        if (level != null && !level.isEmpty()) {
            sql.append("AND HangThanhVien = ? ");
        }
        sql.append("ORDER BY NgayBatDau DESC");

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
                p.setCreator(rs.getString("NguoiTao"));
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public List<Promotion> getPromotionsByDate(String startDate, String endDate) {
        List<Promotion> list = new ArrayList<>();
        // SQL: Lấy các chương trình có hiệu lực nằm trong khoảng người dùng chọn
        String sql = "SELECT * FROM KhuyenMai WHERE NgayBatDau >= ? AND NgayKetThuc <= ? ORDER BY NgayBatDau DESC";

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
                p.setCreator(rs.getString("NguoiTao"));
                // Lưu ý: setActive dựa trên logic Class của bạn (isActive() / setActive())
                p.setActive(rs.getBoolean("TrangThai")); 
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}