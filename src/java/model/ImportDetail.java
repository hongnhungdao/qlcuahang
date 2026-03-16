package model;
import java.util.Date;
import java.math.BigDecimal;

public class ImportDetail {
    private String productId;    // MaThuoc
    private String productName;  // TenThuoc (Dùng để hiển thị lên giao diện)
    private String batchId;      // MaLo
    private Date manufacturingDate; // NgaySanXuat
    private Date expiryDate;     // HanSuDung
    private int quantity;        // SoLuongNhap
    private String unit;
    private BigDecimal importPrice;  // GiaNhap
    private BigDecimal totalPrice;   // ThanhTien
    private BigDecimal salePrice;

    public ImportDetail() {}

    public ImportDetail(String productId, String productName, String batchId, Date manufacturingDate, Date expiryDate, int quantity,String unit, BigDecimal importPrice, BigDecimal totalPrice) {
        this.productId = productId;
        this.productName = productName;
        this.batchId = batchId;
        this.manufacturingDate = manufacturingDate;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
        this.unit = unit;
        this.importPrice = importPrice;
        this.totalPrice = totalPrice;
    }

    // Getters and Setters
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }

    public Date getManufacturingDate() { return manufacturingDate; }
    public void setManufacturingDate(Date manufacturingDate) { this.manufacturingDate = manufacturingDate; }

    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date expiryDate) { this.expiryDate = expiryDate; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public BigDecimal getImportPrice() { return importPrice; }
    public void setImportPrice(BigDecimal importPrice) { this.importPrice = importPrice; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }
}