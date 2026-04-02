/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.Date;

public class ExpiredReport {
    private String productId;      // Tương ứng MaThuoc
    private String productName;    // Tương ứng TenThuoc
    private String categoryName;   // Tương ứng TenLoai (lấy từ bảng danhmuc)
    private String batchId;        // Tương ứng MaLo (từ bảng lothuoc)
    private Date expiryDate;       // Tương ứng HSD (từ bảng lothuoc)
    private int stockQuantity;     // Tương ứng SoLuongTon (từ bảng lothuoc)
    private int daysLeft;          // Số ngày còn lại tính toán từ Servlet/DAO

    // Constructor mặc định
    public ExpiredReport() {
    }

    // Constructor đầy đủ tham số
    public ExpiredReport(String productId, String productName, String categoryName, 
                         String batchId, Date expiryDate, int stockQuantity, int daysLeft) {
        this.productId = productId;
        this.productName = productName;
        this.categoryName = categoryName;
        this.batchId = batchId;
        this.expiryDate = expiryDate;
        this.stockQuantity = stockQuantity;
        this.daysLeft = daysLeft;
    }

    // --- Getters và Setters ---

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

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public int getDaysLeft() {
        return daysLeft;
    }

    public void setDaysLeft(int daysLeft) {
        this.daysLeft = daysLeft;
    }
}