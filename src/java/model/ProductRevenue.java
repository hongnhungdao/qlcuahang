/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.math.BigDecimal;

/**
 * Model dùng cho báo cáo doanh thu theo sản phẩm
 * Đã cập nhật kiểu dữ liệu double cho số lượng để hỗ trợ quy đổi đơn vị lẻ
 */
public class ProductRevenue {
    private String productId;      // MaThuoc
    private String productName;    // TenThuoc
    private String unit;           // Đơn vị hiển thị (Đơn vị lớn cho ml/ống, cơ bản cho loại khác)
    private double totalQuantity;  // Tổng số lượng bán (Dùng double để tránh mất số lẻ khi quy đổi)
    private BigDecimal totalRevenue; // Tổng doanh thu (SUM từ ThanhTien)

    public ProductRevenue() {
    }

    public ProductRevenue(String productId, String productName, String unit, double totalQuantity, BigDecimal totalRevenue) {
        this.productId = productId;
        this.productName = productName;
        this.unit = unit;
        this.totalQuantity = totalQuantity;
        this.totalRevenue = totalRevenue;
    }

    // Getter và Setter
    public String getProductId() { 
        return productId; 
    }
    
    public void setProductId(String productId) { 
        this.productId = productId; 
    }

    public String getProductName() { 
        return productName; 
    }
    
    public void setProductName(String productName) { 
        this.productName = productName; 
    }

    public String getUnit() { 
        return unit; 
    }
    
    public void setUnit(String unit) { 
        this.unit = unit; 
    }

    public double getTotalQuantity() { 
        return totalQuantity; 
    }
    
    public void setTotalQuantity(double totalQuantity) { 
        this.totalQuantity = totalQuantity; 
    }

    public BigDecimal getTotalRevenue() { 
        return totalRevenue; 
    }
    
    public void setTotalRevenue(BigDecimal totalRevenue) { 
        this.totalRevenue = totalRevenue; 
    }
}