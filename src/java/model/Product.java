package model;

import java.math.BigDecimal;

public class Product {
    private String id;              // MaThuoc
    private String categoryId;      // MaDM
    private String supplierId;      // MaNCC
    private String name;            // TenThuoc
    private String baseUnit;        // DonViCoBan
    private String unit;            // DonViLon
    private int conversionRate;     // TyLeQuyDoi
    private BigDecimal price;           // GiaBan
    private String description;     // MoTa
    private String usage;           // CachDung
    private String ingredient;      // ThanhPhan
    private String image;           // HinhAnh
    private BigDecimal profitRate;  // TyLeLoiNhuan
    private int stockQuantity;      // SLTonKho
    private int daysLeft;           //SoNgayHanCon
    private int status;            //TrangThai
    
    public Product() {}

    // Constructor 12 thuộc tính
    public Product(String id, String categoryId, String supplierId, String name, 
                   String baseUnit, String unit, int conversionRate, BigDecimal price, 
                   String description, String usage, String ingredient, String image) {
        this.id = id;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.name = name;
        this.baseUnit = baseUnit;
        this.unit = unit;
        this.conversionRate = conversionRate;
        this.price = price;
        this.description = description;
        this.usage = usage;
        this.ingredient = ingredient;
        this.image = image;
    }

    // Getter & Setter (Nhớ cập nhật đúng tên biến mới)
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public String getSupplierId() { return supplierId; }
    public void setSupplierId(String supplierId) { this.supplierId = supplierId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBaseUnit() { return baseUnit; }
    public void setBaseUnit(String baseUnit) { this.baseUnit = baseUnit; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public int getConversionRate() { return conversionRate; }
    public void setConversionRate(int conversionRate) { this.conversionRate = conversionRate; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getUsage() { return usage; }
    public void setUsage(String usage) { this.usage = usage; }
    public String getIngredient() { return ingredient; }
    public void setIngredient(String ingredient) { this.ingredient = ingredient; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public BigDecimal getProfitRate() { return profitRate; }
    public void setProfitRate(BigDecimal profitRate) { this.profitRate = profitRate; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    
    public int getDaysLeft() {
        return daysLeft;
    }

    public void setDaysLeft(int daysLeft) {
        this.daysLeft = daysLeft;
    }    
    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}