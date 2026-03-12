package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Provider;

public class ProviderDAO {

    public List<Provider> getAllProviders(String keyword) {
        List<Provider> list = new ArrayList<>();
        String sql = "SELECT * FROM nhacungcap WHERE TenNCC LIKE ? OR MaNCC LIKE ? ORDER BY MaNCC DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String search = "%" + (keyword == null ? "" : keyword) + "%";
            ps.setString(1, search);
            ps.setString(2, search);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Provider(
                    rs.getString("MaNCC"),
                    rs.getString("TenNCC"),
                    rs.getString("DiaChi"),
                    rs.getString("SoDienThoai"),
                    rs.getString("Email")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Provider p) {
        String sql = "INSERT INTO nhacungcap (MaNCC, TenNCC, DiaChi, SoDienThoai, Email) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getAddress());
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getEmail());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean update(Provider p) {
        String sql = "UPDATE nhacungcap SET TenNCC=?, DiaChi=?, SoDienThoai=?, Email=? WHERE MaNCC=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getAddress());
            ps.setString(3, p.getPhone());
            ps.setString(4, p.getEmail());
            ps.setString(5, p.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean delete(String id) {
        String sql = "DELETE FROM nhacungcap WHERE MaNCC=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
}