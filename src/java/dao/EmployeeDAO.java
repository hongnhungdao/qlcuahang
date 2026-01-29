package dao;

import model.Employee;
import java.sql.*;

public class EmployeeDAO {
    public Employee login(String user, String pass) {
        String sql = "SELECT * FROM NhanVien WHERE TenDangNhap = ? AND MaNV = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Employee emp = new Employee();
                emp.setEmployeeId(rs.getString("MaNV"));
                emp.setUsername(rs.getString("TenDangNhap"));
                emp.setFullName(rs.getString("HoTen"));
                emp.setRole(rs.getString("PhanQuyen"));
                return emp;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}