package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
//    private static final String URL = "jdbc:mysql://localhost:3306/qlcuahang?useUnicode=yes&characterEncoding=UTF-8"
//            + "&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
 
    private static final String URL = "jdbc:mysql://localhost:3306/qlcuahang?useUnicode=true&characterEncoding=UTF-8&characterSetResults=UTF-8"
        + "&serverTimezone=Asia/Ho_Chi_Minh"
        + "&useSSL=false"
        + "&allowPublicKeyRetrieval=true";    
    private static final String USER = "root"; 
    private static final String PASS = ""; 

    static {
        try {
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




