package dao;

import java.sql.*;
import java.util.*;
import model.Consultation;

public class ConsultationDAO {
    
    public boolean insert(Consultation con) {
        // SQL hỗ trợ 6 cột
        String sql = "INSERT INTO tuvan (MaTV, MaNV, CauHoi, NoiDungTV, NgayTV, HinhAnh) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, con.getId());
            ps.setString(2, con.getEmployeeId());
            ps.setString(3, con.getQuestion());
            ps.setString(4, con.getAnswer());
            ps.setString(5, con.getCreatedAt()); 
            // Nếu con.getImage() là null hoặc rỗng, MySQL sẽ lưu giá trị trống/null
            ps.setString(6, con.getImage()); 

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Consultation> findAll() {
        List<Consultation> list = new ArrayList<>();
        String sql = "SELECT * FROM tuvan ORDER BY NgayTV DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Consultation(
                    rs.getString("MaTV"), 
                    rs.getString("MaNV"),
                    rs.getString("CauHoi"), 
                    rs.getString("NoiDungTV"),
                    rs.getString("NgayTV"),
                    rs.getString("HinhAnh") // Lấy ảnh ra để Admin xem
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    public void delete(String id) {
        String sql = "DELETE FROM tuvan WHERE MaTV = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}