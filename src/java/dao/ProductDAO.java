package dao;

import model.Product;
import model.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    
    
    public List<Product> getAllProducts() {
    List<Product> list = new ArrayList<>();
    String query = "SELECT * FROM thuoc"; 
    try (Connection conn = DB.getConnection(); 
         PreparedStatement ps = conn.prepareStatement(query);
         ResultSet rs = ps.executeQuery()) {
        
        while (rs.next()) {
            list.add(new Product(
                rs.getString("MaThuoc"),      
                rs.getString("TenThuoc"),     
                rs.getString("HinhAnh"),     
                rs.getString("DonViLon"),
                rs.getDouble("DonGia"),    
                rs.getString("MaDM")     
            ));
        }
    } catch (SQLException e) { 
        e.printStackTrace(); 
    }
    return list;
}

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String query = "SELECT * FROM danhmuc";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                list.add(new Category(
                    rs.getString("MaDM"),
                    rs.getString("TenLoai")
                ));
            }
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
        return list;
    }
}