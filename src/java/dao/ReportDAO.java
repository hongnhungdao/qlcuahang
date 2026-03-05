package dao; // Khớp với thư mục chứa file DB.java của bạn

import com.example.model.InventoryReport;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {
    public List<InventoryReport> getInventoryData() {
        List<InventoryReport> list = new ArrayList<>();
        // Lưu ý: Sửa lại tên bảng 'Product' và 'Category' cho khớp với MySQL của bạn
        String sql = "SELECT p.id, p.name, c.name as catName, p.quantity, p.unit " +
                     "FROM product p JOIN category c ON p.category_id = c.id";
        
        try (Connection conn = DB.getConnection();
             PreparedStatement st = conn.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            
            while (rs.next()) {
                list.add(new InventoryReport(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("catName"),
                    rs.getInt("quantity"),
                    rs.getString("unit")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}