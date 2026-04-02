
package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

public class Batch {
    private String batchId;          // MaLo
    private String productId;        // MaThuoc
    private int quantity;            // SoLuongTon
    private BigDecimal importPrice;  // GiaNhap
    private BigDecimal salePrice;    // GiaBan 
    private Date manufacturingDate;  //NgaySX
    private Date expiryDate;         // HSD
    private int quantityToSell;

    // Các trường bổ trợ từ Product để hiển thị
    private String productName;      
    private String baseUnit;         
    private String unit;             
    private String conversionRate;      
    private BigDecimal largePrice;   

    public Batch() {
    }

    // Hàm bổ trợ để làm sạch số lẻ (loại bỏ .000)
    private BigDecimal cleanBigDecimal(BigDecimal value) {
        if (value == null) return BigDecimal.ZERO;
        // setScale(0) để bỏ hẳn phần thập phân, RoundingMode.HALF_UP để làm tròn chuẩn
        return value.setScale(0, RoundingMode.HALF_UP);
    }

    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getImportPrice() { return cleanBigDecimal(importPrice); }
    public void setImportPrice(BigDecimal importPrice) { this.importPrice = importPrice; }

    public BigDecimal getSalePrice() { return cleanBigDecimal(salePrice); }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }

    public Date getManufacturingDate() { return manufacturingDate; }
    public void setManufacturingDate(Date manufacturingDate) { this.manufacturingDate = manufacturingDate; }
    
    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date expiryDate) { this.expiryDate = expiryDate; }

    public int getQuantityToSell() { return quantityToSell; }
    public void setQuantityToSell(int quantityToSell) { this.quantityToSell = quantityToSell; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getBaseUnit() { return baseUnit; }
    public void setBaseUnit(String baseUnit) { this.baseUnit = baseUnit; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getConversionRate() { return conversionRate; }
    public void setConversionRate(String conversionRate) { this.conversionRate = conversionRate; }


    public BigDecimal getLargePrice() {
        BigDecimal result = BigDecimal.ZERO;

        // 1. Ưu tiên dùng largePrice nếu đã được set thủ công
        if (largePrice != null && largePrice.compareTo(BigDecimal.ZERO) > 0) {
            result = largePrice;
        } 
        // 2. Nếu là đơn vị "ml" (Siro, thuốc nước), giá bán chính là giá đơn vị lớn
        else if (baseUnit != null && baseUnit.equalsIgnoreCase("ml")) {
            result = (salePrice != null) ? salePrice : BigDecimal.ZERO;
        }
        // 3. Logic tính toán cho thuốc viên/vỉ (nhân theo tỷ lệ quy đổi)
        else if (salePrice != null && conversionRate != null) {
            try {
                int rate = Integer.parseInt(conversionRate);
                if (rate > 0) {
                    result = salePrice.multiply(new BigDecimal(rate));
                } else {
                    result = salePrice;
                }
            } catch (Exception e) {
                result = salePrice;
            }
        } 
        // 4. Trường hợp mặc định
        else {
            result = (salePrice != null) ? salePrice : BigDecimal.ZERO;
        }

        return cleanBigDecimal(result);
    }
    
    public void setLargePrice(BigDecimal largePrice) { this.largePrice = largePrice; }
}