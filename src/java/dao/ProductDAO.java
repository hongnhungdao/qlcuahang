package dao;

import model.Product;
import model.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // 1. Lấy toàn bộ danh sách thuốc (Dùng cho trang Home và Admin)
    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM thuoc";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. Lấy chi tiết 1 loại thuốc theo ID (Đầy đủ 12 thuộc tính)
    public Product getProductByID(String id) {
        String sql = "SELECT * FROM thuoc WHERE MaThuoc = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. Thêm mới thuốc
    public boolean insertProduct(Product p) {
        String sql = "INSERT INTO thuoc (MaThuoc, MaDM, MaNCC, TenThuoc, DonViCoBan, DonViLon, TyLeQuyDoi, DonGia, MoTa, CachDung, ThanhPhan, HinhAnh) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getCategoryId());
            ps.setString(3, p.getSupplierId());
            ps.setString(4, p.getName());
            ps.setString(5, p.getBaseUnit());
            ps.setString(6, p.getUnit());
            ps.setInt(7, p.getConversionRate());
            ps.setDouble(8, p.getPrice());
            ps.setString(9, p.getDescription());
            ps.setString(10, p.getUsage());
            ps.setString(11, p.getIngredient());
            ps.setString(12, p.getImage());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. Cập nhật thông tin thuốc
    public boolean updateProduct(Product p) {
        String sql = "UPDATE thuoc SET MaDM=?, MaNCC=?, TenThuoc=?, DonViCoBan=?, DonViLon=?, TyLeQuyDoi=?, DonGia=?, MoTa=?, CachDung=?, ThanhPhan=?, HinhAnh=? WHERE MaThuoc=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getCategoryId());
            ps.setString(2, p.getSupplierId());
            ps.setString(3, p.getName());
            ps.setString(4, p.getBaseUnit());
            ps.setString(5, p.getUnit());
            ps.setInt(6, p.getConversionRate());
            ps.setDouble(7, p.getPrice());
            ps.setString(8, p.getDescription());
            ps.setString(9, p.getUsage());
            ps.setString(10, p.getIngredient());
            ps.setString(11, p.getImage());
            ps.setString(12, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 5. Xóa thuốc
    public boolean deleteProduct(String id) {
        String sql = "DELETE FROM thuoc WHERE MaThuoc = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 6. Lọc sản phẩm theo Danh mục và Giá (Dùng cho HomeServlet)
    public List<Product> getProductsByFilter(String categoryId, String priceRange) {
        List<Product> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM thuoc WHERE 1=1");
        
        if (categoryId != null && !categoryId.isEmpty()) {
            sql.append(" AND MaDM = '").append(categoryId).append("'");
        }
        
        if (priceRange != null && !priceRange.isEmpty()) {
            switch (priceRange) {
                case "under100": sql.append(" AND DonGia < 100000"); break;
                case "100-500": sql.append(" AND DonGia BETWEEN 100000 AND 500000"); break;
                case "over500": sql.append(" AND DonGia > 500000"); break;
            }
        }

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString());
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToProduct(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 7. Lấy danh sách danh mục
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT * FROM danhmuc";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(rs.getString("MaDM"), rs.getString("TenDM"), rs.getString("MoTa")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Hàm phụ để tránh lặp code khi map dữ liệu từ Database sang Object Product
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        return new Product(
            rs.getString("MaThuoc"),
            rs.getString("MaDM"),
            rs.getString("MaNCC"),
            rs.getString("TenThuoc"),
            rs.getString("DonViCoBan"),
            rs.getString("DonViLon"),
            rs.getInt("TyLeQuyDoi"),
            rs.getDouble("DonGia"),
            rs.getString("MoTa"),
            rs.getString("CachDung"),
            rs.getString("ThanhPhan"),
            rs.getString("HinhAnh")
        );
    }
    
    // Thêm các phương thức DanhMuc


// 2. Tìm kiếm danh mục theo tên (Phục vụ chức năng Search trong CategoryServlet)
public List<Category> searchCategoriesByName(String keyword) {
    List<Category> list = new ArrayList<>();
    String sql = "SELECT * FROM danhmuc WHERE TenDM LIKE ?";
    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, "%" + keyword + "%");
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(
                    rs.getString("MaDM"), 
                    rs.getString("TenDM"), 
                    rs.getString("MoTa")
                ));
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}

// 3. Thêm mới danh mục
public boolean insertCategory(Category cat) {
    String sql = "INSERT INTO danhmuc (MaDM, TenDM, MoTa) VALUES (?, ?, ?)";
    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, cat.getId());
        ps.setString(2, cat.getName());
        ps.setString(3, cat.getDescription());
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

// 4. Cập nhật danh mục
public boolean updateCategory(Category cat) {
    String sql = "UPDATE danhmuc SET TenDM = ?, MoTa = ? WHERE MaDM = ?";
    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, cat.getName());
        ps.setString(2, cat.getDescription());
        ps.setString(3, cat.getId());
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

// 5. Xóa danh mục
public boolean deleteCategory(String id) {
    // Lưu ý: SQL sẽ báo lỗi nếu danh mục này đang có thuốc (khóa ngoại)
    String sql = "DELETE FROM danhmuc WHERE MaDM = ?";
    try (Connection conn = DB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, id);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        // Nếu lỗi do ràng buộc khóa ngoại, Servlet sẽ nhận được false và hiện thông báo phù hợp
        e.printStackTrace();
        return false;
    }
}
}