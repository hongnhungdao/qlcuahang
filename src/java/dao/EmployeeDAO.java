package dao;

import model.Employee;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class EmployeeDAO {
    public Employee login(String user, String pass) {
        // Kiểm tra đúng bảng NhanVien và cột MatKhau
        String sql = "SELECT * FROM NhanVien WHERE TenDangNhap = ? AND MatKhau = ?"; 
        
        try (Connection conn = DB.getConnection(); // Gọi kết nối từ DB.java
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.trim()); 
            ps.setString(2, pass.trim());
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                Employee emp = new Employee();
                emp.setEmployeeId(rs.getString("MaNV"));
                emp.setUsername(rs.getString("TenDangNhap"));
                emp.setPassword(rs.getString("MatKhau"));
                emp.setFullName(rs.getString("HoTen"));
                emp.setRole(rs.getString("PhanQuyen"));
                return emp;
            }
        } catch (Exception e) {
            // In lỗi ra khung Output để debug nếu kết nối CSDL có vấn đề
            e.printStackTrace();
        }
        return null;
    }
}