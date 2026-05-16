package dao;

import model.Provider;
import dao.DB; 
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

    private Product mapProduct(ResultSet rs) throws Exception {
        Product p = new Product();
        p.setId(rs.getString("MaThuoc"));
        p.setCategoryId(rs.getString("MaDM"));
        p.setSupplierId(rs.getString("MaNCC"));
        p.setName(rs.getString("TenThuoc"));
        p.setBaseUnit(rs.getString("DonViCoBan"));
        p.setUnit(rs.getString("DonViLon"));
        p.setConversionRate(rs.getInt("TyLeQuyDoi"));
        p.setPrice(rs.getBigDecimal("GiaBan"));
        p.setDescription(rs.getString("MoTa"));
        p.setUsage(rs.getString("CachDung"));
        p.setIngredient(rs.getString("ThanhPhan"));
        p.setImage(rs.getString("HinhAnh")); 
        p.setStatus(rs.getInt("TrangThai")); 
        
        // Dùng try-catch cho các trường JOIN để không bị lỗi khi Query đơn giản
        try { p.setProfitRate(rs.getBigDecimal("TiLeLoiNhuan")); } catch (Exception e) {}
        try { p.setStockQuantity(rs.getInt("TongTon")); } catch (Exception e) {}
        
        return p;
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        // THÊM: WHERE t.TrangThai = 1 để chỉ lấy thuốc đang bán
        String sql = "SELECT t.*, d.TiLeLoiNhuan, " +
             "(SELECT SUM(SoLuongTon) FROM lothuoc WHERE MaThuoc = t.MaThuoc) as TongTon " +
             "FROM Thuoc t LEFT JOIN DanhMuc d ON t.MaDM = d.MaDM " +
             "WHERE t.TrangThai = 1";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { list.add(mapProduct(rs)); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Product> getSimpleList() {
        List<Product> list = new ArrayList<>();
        
        // Query lấy các thông tin cơ bản và TiLeLoiNhuan từ bảng danh mục
        // THÊM: WHERE t.TrangThai = 1
        String sql = "SELECT t.MaThuoc, t.TenThuoc, t.DonViLon, t.DonViCoBan, " +
                     "t.TyLeQuyDoi, t.MaNCC, t.TrangThai, d.TiLeLoiNhuan " +
                     "FROM Thuoc t " +
                     "LEFT JOIN DanhMuc d ON t.MaDM = d.MaDM " +
                     "WHERE t.TrangThai = 1"; 

        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Product t = new Product();
                
                t.setId(rs.getString("MaThuoc"));
                t.setName(rs.getString("TenThuoc"));
                t.setSupplierId(rs.getString("MaNCC"));
                
                t.setUnit(rs.getString("DonViLon"));      
                t.setBaseUnit(rs.getString("DonViCoBan")); 
                t.setConversionRate(rs.getInt("TyLeQuyDoi"));
                
                t.setProfitRate(rs.getBigDecimal("TiLeLoiNhuan"));
                // THÊM: Lấy thuộc tính trạng thái
                t.setStatus(rs.getInt("TrangThai")); 
                
                list.add(t);
            }
        } catch (Exception e) {
            System.err.println("Lỗi tại ProductDAO.getSimpleList: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public Product getProductByID(String id) {
        // Có thể giữ nguyên hàm này để có thể xem lại chi tiết thuốc kể cả khi nó đã bị xóa mềm
        String sql = "SELECT t.*, d.TiLeLoiNhuan, " +
                     "(SELECT SUM(SoLuongTon) FROM lothuoc WHERE MaThuoc = t.MaThuoc) as TongTon " +
                     "FROM Thuoc t LEFT JOIN DanhMuc d ON t.MaDM = d.MaDM WHERE t.MaThuoc = ?";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapProduct(rs);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public List<Batch> getAvailableBatches(String productId, int quantityNeeded) {
        List<Batch> selectedBatches = new ArrayList<>();
        String sql = "SELECT MaLo, MaThuoc, SoLuongTon, GiaBan, NgaySX, HSD FROM lothuoc " +
                     "WHERE MaThuoc = ? AND SoLuongTon > 0 ORDER BY HSD ASC";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                int remaining = quantityNeeded;
                while (rs.next() && remaining > 0) {
                    int stock = rs.getInt("SoLuongTon");
                    int take = Math.min(stock, remaining);
                    Batch b = new Batch();
                    b.setBatchId(rs.getString("MaLo"));
                    b.setProductId(rs.getString("MaThuoc"));
                    b.setQuantityToSell(take); 
                    b.setSalePrice(rs.getBigDecimal("GiaBan"));
                    b.setManufacturingDate(rs.getDate("NgaySX"));
                    b.setExpiryDate(rs.getDate("HSD"));
                    selectedBatches.add(b);
                    remaining -= take;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return selectedBatches; 
    }

    // --- QUẢN LÝ DANH MỤC --- (Giữ nguyên)
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String query = "SELECT * FROM DanhMuc";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(
                        rs.getString("MaDM"), 
                        rs.getString("TenLoai"), 
                        rs.getInt("TiLeLoiNhuan"),
                        rs.getString("CongDungChinh")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Category> searchCategoriesByName(String keyword) {
        List<Category> list = new ArrayList<>();
        String query = "SELECT * FROM DanhMuc WHERE TenLoai LIKE ?";
        try (Connection conn = new DB().getConnection();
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
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean insertCategory(Category cat) {
        String query = "INSERT INTO DanhMuc (MaDM, TenLoai, CongDungChinh, TiLeLoiNhuan) VALUES (?, ?, ?, ?)";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, cat.getId());
            ps.setString(2, cat.getName());
            ps.setString(3, cat.getDescription());
            ps.setInt(4, cat.getProfitMargin()); 
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean updateCategory(Category cat) {
        String query = "UPDATE DanhMuc SET TenLoai = ?, CongDungChinh = ?, TiLeLoiNhuan = ? WHERE MaDM = ?";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, cat.getName());
            ps.setString(2, cat.getDescription());
            ps.setInt(3, cat.getProfitMargin());
            ps.setString(4, cat.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean deleteCategory(String id) {
        String query = "DELETE FROM DanhMuc WHERE MaDM = ?";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // --- QUẢN LÝ SẢN PHẨM ---
    public List<Product> searchProducts(String keyword) {
        List<Product> list = new ArrayList<>();
        // THÊM: AND t.TrangThai = 1 để chỉ tìm kiếm thuốc chưa bị xóa
        String sql = "SELECT t.*, d.TiLeLoiNhuan, (SELECT SUM(SoLuongTon) FROM lothuoc WHERE MaThuoc = t.MaThuoc) as TongTon " +
                     "FROM Thuoc t LEFT JOIN DanhMuc d ON t.MaDM = d.MaDM " +
                     "WHERE t.TrangThai = 1 AND (t.TenThuoc LIKE ? OR t.MaThuoc LIKE ?)";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { list.add(mapProduct(rs)); }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Product> getFilteredProducts(String cid, String priceRange) {
        List<Product> list = new ArrayList<>();
        // THÊM: WHERE t.TrangThai = 1
        StringBuilder query = new StringBuilder("SELECT t.*, d.TiLeLoiNhuan, (SELECT SUM(SoLuongTon) FROM lothuoc WHERE MaThuoc = t.MaThuoc) as TongTon " +
                                               "FROM Thuoc t LEFT JOIN DanhMuc d ON t.MaDM = d.MaDM WHERE t.TrangThai = 1");
        if (cid != null && !cid.equals("0")) query.append(" AND t.MaDM = ?");
        if (priceRange != null && !priceRange.equals("0")) {
            if (priceRange.equals("1")) query.append(" AND t.GiaBan < 100000");
            else if (priceRange.equals("2")) query.append(" AND t.GiaBan BETWEEN 100000 AND 500000");
            else if (priceRange.equals("3")) query.append(" AND t.GiaBan > 500000");
        }
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(query.toString())) {
            if (cid != null && !cid.equals("0")) ps.setString(1, cid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { list.add(mapProduct(rs)); }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean insertProduct(Product p) {
        // Lưu ý: Không cần thêm TrangThai vào INSERT vì MySQL sẽ tự default = 1
        String query = "INSERT INTO Thuoc (MaThuoc, MaDM, MaNCC, TenThuoc, DonViCoBan, DonViLon, TyLeQuyDoi, GiaBan, MoTa, CachDung, ThanhPhan, HinhAnh) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = new DB().getConnection();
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
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean updateProduct(Product p) {
        String query = "UPDATE Thuoc SET MaDM=?, MaNCC=?, TenThuoc=?, DonViCoBan=?, DonViLon=?, TyLeQuyDoi=?, GiaBan=?, MoTa=?, CachDung=?, ThanhPhan=?, HinhAnh=? WHERE MaThuoc=?";
        try (Connection conn = new DB().getConnection();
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
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // --- SỬA THÀNH SOFT DELETE ---
    public boolean deleteProduct(String id) {
        String hardDeleteQuery = "DELETE FROM Thuoc WHERE MaThuoc = ?";
        String softDeleteQuery = "UPDATE Thuoc SET TrangThai = 0 WHERE MaThuoc = ?";
        
        try (Connection conn = new DB().getConnection();
             PreparedStatement psHard = conn.prepareStatement(hardDeleteQuery)) {
            
            psHard.setString(1, id);
            // 1. THỬ XÓA CỨNG: Nếu thành công, thuốc chưa từng giao dịch sẽ bay màu vĩnh viễn (không vào thùng rác)
            return psHard.executeUpdate() > 0;
            
        } catch (java.sql.SQLException e) {
            // 2. NẾU BẮT ĐƯỢC LỖI SQL: 99% là lỗi Ràng buộc Khóa Ngoại (Foreign Key) do thuốc đã phát sinh hóa đơn/lô thuốc.
            // -> CHUYỂN SANG LUỒNG XÓA MỀM (Đẩy vào thùng rác)
            try (Connection conn = new DB().getConnection();
                 PreparedStatement psSoft = conn.prepareStatement(softDeleteQuery)) {
                 
                psSoft.setString(1, id);
                return psSoft.executeUpdate() > 0; // Cập nhật TrangThai = 0
                
            } catch (Exception ex) {
                ex.printStackTrace();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

     public List<Provider> getAllSuppliers() {
        List<Provider> list = new ArrayList<>();
        // Truy vấn toàn bộ bảng nhacungcap
        String query = "SELECT * FROM nhacungcap ORDER BY MaNCC ASC";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { 
                // Tạo đối tượng Provider giống hệt như bên ProviderDAO
                list.add(new Provider(
                    rs.getString("MaNCC"),
                    rs.getString("TenNCC"),
                    rs.getString("DiaChi"),
                    rs.getString("SoDienThoai"),
                    rs.getString("Email")
                ));
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
        return list;
    }

    public List<String> getBaseUnits() {
        List<String> list = new ArrayList<>();
        // Tùy chọn: Có thể thêm điều kiện TrangThai = 1 nếu chỉ muốn gợi ý đơn vị từ thuốc đang bán
        String query = "SELECT DISTINCT DonViCoBan FROM Thuoc WHERE DonViCoBan IS NOT NULL AND TrangThai = 1";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { list.add(rs.getString(1)); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<String> getLargeUnits() {
        List<String> list = new ArrayList<>();
        // Tùy chọn: Thêm TrangThai = 1
        String query = "SELECT DISTINCT DonViLon FROM Thuoc WHERE DonViLon IS NOT NULL AND TrangThai = 1";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { list.add(rs.getString(1)); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // --- HÀM KHÔI PHỤC ---
    public List<String> getAllUnits() {
        List<String> list = new ArrayList<>();
        // Tùy chọn: Thêm TrangThai = 1
        String query = "SELECT DISTINCT DonViCoBan FROM Thuoc WHERE TrangThai = 1 UNION SELECT DISTINCT DonViLon FROM Thuoc WHERE TrangThai = 1";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    // 1. Hàm lấy danh sách thuốc ĐÃ XÓA (TrangThai = 0)
    public List<Product> getDeletedProducts() {
        List<Product> list = new ArrayList<>();
        // Query chỉ lấy những thuốc có TrangThai = 0
        String sql = "SELECT t.*, d.TiLeLoiNhuan, (SELECT SUM(SoLuongTon) FROM lothuoc WHERE MaThuoc = t.MaThuoc) as TongTon " +
                     "FROM Thuoc t LEFT JOIN DanhMuc d ON t.MaDM = d.MaDM " +
                     "WHERE t.TrangThai = 0";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { list.add(mapProduct(rs)); }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 2. Hàm KHÔI PHỤC thuốc (Soft Restore)
    public boolean restoreProduct(String id) {
        // Chuyển trạng thái từ 0 về lại 1
        String query = "UPDATE Thuoc SET TrangThai = 1 WHERE MaThuoc = ?";
        try (Connection conn = new DB().getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
}