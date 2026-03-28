package dao;

import model.Employee;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    
    // 1. Hàm đăng nhập
    public Employee login(String user, String pass) {
        String sql = "SELECT * FROM nhanvien WHERE TRIM(TenDangNhap) = ? AND TRIM(MatKhau) = ?"; 
        try (Connection conn = DB.getConnection(); 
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
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // 2. Kiểm tra tài khoản để quên mật khẩu
    public boolean checkAccount(String user, String phone) {
        String sql = "SELECT * FROM nhanvien WHERE TRIM(TenDangNhap) = ? AND TRIM(SoDienThoai) = ?";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.trim());
            ps.setString(2, phone.trim());
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // 3. Đặt lại mật khẩu về mặc định
    public void resetPassword(String user) {
        String sql = "UPDATE nhanvien SET MatKhau = '123456' WHERE TRIM(TenDangNhap) = ?";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.trim());
            ps.executeUpdate(); 
        } catch (Exception e) { e.printStackTrace(); }
    }
    
    // 4. Lấy mã nhân viên tự động
    public String getNextEmployeeID() {
        String sql = "SELECT MaNV FROM nhanvien WHERE MaNV LIKE 'NV%' ORDER BY LENGTH(MaNV) DESC, MaNV DESC LIMIT 1";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String lastID = rs.getString("MaNV");
                if (lastID != null && lastID.length() >= 3) {
                    int number = Integer.parseInt(lastID.substring(2));
                    return String.format("NV%02d", number + 1); 
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "NV01"; 
    }

    // 5. Kiểm tra Username tồn tại
    public boolean checkUserExist(String user) {
        String sql = "SELECT * FROM nhanvien WHERE TRIM(TenDangNhap) = ?";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.trim());
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // 6. Đăng ký nhân viên mới
    public boolean registerEmployee(String id, String name, String phone, String user, String pass, String role) {
        String sql = "INSERT INTO nhanvien (MaNV, HoTen, SoDienThoai, TenDangNhap, MatKhau, PhanQuyen) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id.trim());
            ps.setString(2, name.trim());
            ps.setString(3, phone.trim());
            ps.setString(4, user.trim());
            ps.setString(5, pass.trim());
            ps.setString(6, role.trim());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
    
    // 7. Thay đổi mật khẩu
    public boolean changePassword(String username, String newPass) {
        String sql = "UPDATE nhanvien SET MatKhau = ? WHERE TenDangNhap = ?";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPass.trim());
            ps.setString(2, username.trim());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
    
    // 8. Lấy toàn bộ nhân viên
    public List<Employee> getAllEmployee() {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM nhanvien";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Employee emp = new Employee();
                emp.setEmployeeId(rs.getString("MaNV"));
                emp.setFullName(rs.getString("HoTen"));
                emp.setPhone(rs.getString("SoDienThoai"));
                emp.setUsername(rs.getString("TenDangNhap"));
                emp.setPassword(rs.getString("MatKhau"));
                emp.setRole(rs.getString("PhanQuyen"));
                list.add(emp);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 9. Xóa nhân viên
    public boolean deleteEmployee(String id) {
        String sql = "DELETE FROM nhanvien WHERE MaNV = ?";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
    
    // 10. Lấy nhân viên theo ID
    public Employee getEmployeeByID(String id) {
        String sql = "SELECT * FROM nhanvien WHERE MaNV = ?";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Employee emp = new Employee();
                emp.setEmployeeId(rs.getString("MaNV"));
                emp.setFullName(rs.getString("HoTen"));
                emp.setPhone(rs.getString("SoDienThoai"));
                emp.setUsername(rs.getString("TenDangNhap"));
                emp.setPassword(rs.getString("MatKhau"));
                emp.setRole(rs.getString("PhanQuyen"));
                return emp;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
    
    // 11. Cập nhật nhân viên
    public boolean updateEmployee(String id, String name, String phone, String user, String role) {
            // Thêm TenDangNhap = ? vào câu lệnh SQL
            String sql = "UPDATE nhanvien SET HoTen = ?, SoDienThoai = ?, TenDangNhap = ?, PhanQuyen = ? WHERE MaNV = ?";
            try (Connection conn = DB.getConnection(); 
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name.trim());
                ps.setString(2, phone.trim());
                ps.setString(3, user.trim()); // Gán giá trị username mới
                ps.setString(4, role.trim());
                ps.setString(5, id.trim());
                return ps.executeUpdate() > 0;
            } catch (Exception e) { e.printStackTrace(); }
            return false;
        }

    /**
     * MỚI: 12. Hàm tìm kiếm nhân viên theo Tên hoặc Số điện thoại
     */
    public List<Employee> searchEmployee(String txt) {
        List<Employee> list = new ArrayList<>();
        // Sử dụng LIKE và % để tìm kiếm chuỗi con chứa từ khóa
        String sql = "SELECT * FROM nhanvien WHERE HoTen LIKE ? OR SoDienThoai LIKE ?";
        try (Connection conn = DB.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + txt + "%");
            ps.setString(2, "%" + txt + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Employee emp = new Employee();
                emp.setEmployeeId(rs.getString("MaNV"));
                emp.setFullName(rs.getString("HoTen"));
                emp.setPhone(rs.getString("SoDienThoai"));
                emp.setUsername(rs.getString("TenDangNhap"));
                emp.setPassword(rs.getString("MatKhau"));
                emp.setRole(rs.getString("PhanQuyen"));
                list.add(emp);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    
}