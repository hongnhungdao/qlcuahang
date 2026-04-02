
package model;
import java.math.BigDecimal;

public class OrderDetail {
    private String productId;       //MaThuoc
    private String productName;     //TenThuoc
    private String batchId;         //MaLo
    private String unit;            //DonViTinh
    private int quantity;           //SoLuonBan
    private BigDecimal price;       //GiaBan
    private BigDecimal totalPrice;  //TongTien
    

    public OrderDetail() {}

    public OrderDetail(String productId, String batchId, String unit, int quantity, BigDecimal price) {
        this.productId = productId;
        this.batchId = batchId;
        this.unit = unit;
        this.quantity = quantity;
        this.price = price;
        if (price != null) {
            this.totalPrice = price.multiply(new BigDecimal(quantity));
        } else {
            this.totalPrice = BigDecimal.ZERO;
        } 
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { 
        this.quantity = quantity;
        // Cập nhật lại totalPrice khi số lượng thay đổi
        if (this.price != null) {
            this.totalPrice = this.price.multiply(new BigDecimal(quantity));
        }
    }    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { 
            this.price = price;
            // Cập nhật lại totalPrice khi giá thay đổi
            if (price != null) {
                this.totalPrice = price.multiply(new BigDecimal(this.quantity));
            }
    }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
}