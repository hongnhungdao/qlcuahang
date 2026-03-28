package dao;

import model.Product;
import model.Category;
import model.Batch;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class ProductDAO {

    // Không cần Connection, PreparedStatement toàn cục để tránh lỗi "dòng chảy" dữ liệu (Stream closed)
    // Mỗi hàm sẽ tự mở và tự đóng kết nối để đảm bảo an toàn.

    // Helper: Map dữ liệu từ ResultSet sang Product object (12 thuộc tính)
    private Product mapProduct(ResultSet rs) throws Exception {
        return new Product(
                rs.getString("MaThuoc"),
                rs.getString("MaDM"),
                rs.getString("MaNCC"),
                rs.getString("TenThuoc"),
                rs.getString("DonViCoBan"),
                rs.getString("DonViLon"),
                rs.getInt("TyLeQuyDoi"),
                rs.getBigDecimal("GiaBan"),
                rs.getString("MoTa"),
                rs.getString("CachDung"),
                rs.getString("ThanhPhan"),
                rs.getString("HinhAnh")
        );
    }

    // =========================================================
    // PHẦN CHO HOMESERVLET & PRODUCTSERVLET
    // =========================================================

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM thuoc"; 

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapProduct(rs)); 
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Product> getFilteredProducts(String cid, String priceRange) {
        List<Product> list = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM thuoc WHERE 1=1");
        
        if (cid != null && !cid.equals("0")) {
            query.append(" AND MaDM = ?");
        }
        
        if (priceRange != null && !priceRange.equals("0")) {
            if (priceRange.equals("1")) query.append(" AND GiaBan < 100000");
            else if (priceRange.equals("2")) query.append(" AND GiaBan BETWEEN 100000 AND 500000");
            else if (priceRange.equals("3")) query.append(" AND GiaBan > 500000");
        }

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query.toString())) {
            if (cid != null && !cid.equals("0")) {
                ps.setString(1, cid);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapProduct(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> searchProducts(String keyword) {
        List<Product> list = new ArrayList<>();
        String query = "SELECT * FROM thuoc WHERE TenThuoc LIKE ? OR MaThuoc LIKE ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapProduct(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertProduct(Product p) {
        String query = "INSERT INTO thuoc (MaThuoc, MaDM, MaNCC, TenThuoc, DonViCoBan, DonViLon, TyLeQuyDoi, GiaBan, MoTa, CachDung, ThanhPhan, HinhAnh) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getCategoryId());
            ps.setString(3, p.getSupplierId());
            ps.setString(4, p.getName());
            ps.setString(5, p.getBaseUnit());
            ps.setString(6, p.getUnit());
            ps.setInt(7, p.getConversionRate());
            ps.setBigDecimal(8, p.getPrice());
            ps.setString(9, p.getDescription());
            ps.setString(10, p.getUsage());
            ps.setString(11, p.getIngredient());
            ps.setString(12, p.getImage());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProduct(Product p) {
        String query = "UPDATE thuoc SET MaDM=?, MaNCC=?, TenThuoc=?, DonViCoBan=?, DonViLon=?, TyLeQuyDoi=?, GiaBan=?, MoTa=?, CachDung=?, ThanhPhan=?, HinhAnh=? WHERE MaThuoc=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, p.getCategoryId());
            ps.setString(2, p.getSupplierId());
            ps.setString(3, p.getName());
            ps.setString(4, p.getBaseUnit());
            ps.setString(5, p.getUnit());
            ps.setInt(6, p.getConversionRate());
            ps.setBigDecimal(7, p.getPrice());
            ps.setString(8, p.getDescription());
            ps.setString(9, p.getUsage());
            ps.setString(10, p.getIngredient());
            ps.setString(11, p.getImage());
            ps.setString(12, p.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteProduct(String id) {
        String query = "DELETE FROM thuoc WHERE MaThuoc = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // PHẦN CHO CATEGORYSERVLET (DANH MỤC)
    // =========================================================

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String query = "SELECT * FROM danhmuc";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(
                        rs.getString("MaDM"),
                        rs.getString("TenLoai"),
                        rs.getInt("TiLeLoiNhuan"), // Đã sửa sang int
                        rs.getString("CongDungChinh")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Category> searchCategoriesByName(String keyword) {
        List<Category> list = new ArrayList<>();
        String query = "SELECT * FROM danhmuc WHERE TenLoai LIKE ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Category(
                            rs.getString("MaDM"),
                            rs.getString("TenLoai"),
                            rs.getInt("TiLeLoiNhuan"),
                            rs.getString("CongDungChinh")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertCategory(Category cat) {
        // MaDM, TenLoai, TiLeLoiNhuan, CongDungChinh
        String query = "INSERT INTO danhmuc (MaDM, TenLoai, TiLeLoiNhuan, CongDungChinh) VALUES (?, ?, ?, ?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, cat.getId());
            ps.setString(2, cat.getName());
            ps.setInt(3, cat.getProfitMargin());
            ps.setString(4, cat.getDescription());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateCategory(Category cat) {
        String query = "UPDATE danhmuc SET TenLoai = ?, TiLeLoiNhuan = ?, CongDungChinh = ? WHERE MaDM = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, cat.getName());
            ps.setInt(2, cat.getProfitMargin());
            ps.setString(3, cat.getDescription());
            ps.setString(4, cat.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteCategory(String id) {
        String query = "DELETE FROM danhmuc WHERE MaDM = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // =========================================================
    // CÁC HÀM TIỆN ÍCH ĐƠN VỊ & NHÀ CUNG CẤP
    // =========================================================
    
    public List<String> getAllUnits() {
        List<String> list = new ArrayList<>();
        // Lấy các đơn vị duy nhất từ cả 2 cột DonViCoBan và DonViLon
        String query = "SELECT DISTINCT DonViCoBan FROM thuoc UNION SELECT DISTINCT DonViLon FROM thuoc";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    
    public List<String> getAllSuppliers() {
        List<String> list = new ArrayList<>();
        String query = "SELECT DISTINCT MaNCC FROM thuoc"; 
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<String> getBaseUnits() {
        List<String> list = new ArrayList<>();
        String query = "SELECT DISTINCT DonViCoBan FROM thuoc WHERE DonViCoBan IS NOT NULL";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { list.add(rs.getString(1)); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<String> getLargeUnits() {
        List<String> list = new ArrayList<>();
        String query = "SELECT DISTINCT DonViLon FROM thuoc WHERE DonViLon IS NOT NULL";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { list.add(rs.getString(1)); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Product> getSimpleList() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT MaThuoc, TenThuoc, DonViLon, MaNCC FROM thuoc"; 
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product t = new Product();
                t.setId(rs.getString("MaThuoc"));
                t.setName(rs.getString("TenThuoc"));
                t.setUnit(rs.getString("DonViLon"));
                t.setSupplierId(rs.getString("MaNCC"));
                list.add(t);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    
    // =========================================================
    // QUẢN LÝ LÔ HÀNG (BATCH)
    // =========================================================

    public List<Batch> getAvailableBatches(String productId, int quantityNeeded) {
        List<Batch> selectedBatches = new ArrayList<>();
        // Sắp xếp HSD tăng dần (ASC) - Lô nào sắp hết hạn thì lấy trước (FEFO)
        String sql = "SELECT MaLo, MaThuoc, SoLuongTon, GiaBan, HSD FROM lothuoc " +
                     "WHERE MaThuoc = ? AND SoLuongTon > 0 ORDER BY HSD ASC";

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, productId);
            ResultSet rs = ps.executeQuery();

            int remaining = quantityNeeded;
            while (rs.next() && remaining > 0) {
                int stock = rs.getInt("SoLuongTon");
                int take = Math.min(stock, remaining); 

                Batch b = new Batch();
                b.setBatchId(rs.getString("MaLo"));
                b.setProductId(rs.getString("MaThuoc"));
                b.setQuantityToSell(take); 
                b.setSalePrice(rs.getBigDecimal("GiaBan"));
                b.setExpiryDate(rs.getDate("HSD"));

                selectedBatches.add(b);
                remaining -= take; 
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
        return selectedBatches; 
    }
    
    public Product getProductByID(String id) {
        String sql = "SELECT * FROM thuoc WHERE MaThuoc = ?"; 
        
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProduct(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); 
        }
        return null;
    }
}