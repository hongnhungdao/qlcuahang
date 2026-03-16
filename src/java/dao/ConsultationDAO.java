package dao;

import java.sql.*;
import java.util.*;
import model.Consultation;

public class ConsultationDAO {
    
        public boolean insert(Consultation con) {
         // Thêm cột thứ 5 vào SQL
         String sql = "INSERT INTO tuvan (MaTV, MaNV, CauHoi, NoiDungTV, NgayTV) VALUES (?, ?, ?, ?, ?)";
         try (Connection conn = DB.getConnection(); 
              PreparedStatement ps = conn.prepareStatement(sql)) {

             ps.setString(1, con.getId());
             ps.setString(2, con.getEmployeeId());
             ps.setString(3, con.getQuestion());
             ps.setString(4, con.getAnswer());
             ps.setString(5, con.getCreatedAt()); // Lưu chuỗi ngày tháng vào cột thứ 5

             return ps.executeUpdate() > 0;
         } catch (SQLException e) {
             e.printStackTrace();
         }
         return false;
     }

    // 2. Hàm xóa để Admin giảm tải CSDL
    public void delete(String id) {
        String sql = "DELETE FROM tuvan WHERE MaTV = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // 3. Lấy danh sách cho Admin quản lý
    public List<Consultation> findAll() {
        List<Consultation> list = new ArrayList<>();
        String sql = "SELECT * FROM tuvan ORDER BY NgayTV DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Consultation(
                    rs.getString("MaTV"), rs.getString("MaNV"),
                    rs.getString("CauHoi"), rs.getString("NoiDungTV"),
                    rs.getString("NgayTV")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
