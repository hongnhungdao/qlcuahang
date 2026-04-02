//package com.example.model;
package model;

public class InventoryReport {
    private String productId;
    private String productName;
    private String categoryName;
    private int stockQuantity;
    private String unit;
    private String status; // Ví dụ: "Sắp hết hàng", "Còn hàng"

    // Constructor, Getters và Setters
    public InventoryReport(String productId, String productName, String categoryName, int stockQuantity, String unit) {
        this.productId = productId;
        this.productName = productName;
        this.categoryName = categoryName;
        this.stockQuantity = stockQuantity;
        this.unit = unit;
        this.status = (stockQuantity <= 10) ? "Sắp hết hàng" : "Còn hàng";
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public String getStatus() {
        return status;
    }
    
}
