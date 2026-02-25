package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    // Thêm tham số serverTimezone và allowPublicKeyRetrieval để tránh lỗi kết nối trên một số bản MySQL mới
    private static final String URL = "jdbc:mysql://localhost:3306/qlcuahang?useUnicode=yes&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root"; 
    private static final String PASS = ""; // Đảm bảo mật khẩu này khớp với cấu hình Laragon/XAMPP của bạn

    static {
        try {
            // Sử dụng driver mới nhất của MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Lỗi: Không tìm thấy Driver MySQL! Hãy kiểm tra thư viện .jar trong project.");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}