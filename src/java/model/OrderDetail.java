
package model;

public class OrderDetail {
    private String productId;
    private String productName;
    private String batchId;
    private String unit;
    private int quantity;
    private double price;
    private double totalPrice;

    public OrderDetail() {}

    public OrderDetail(String productId, String batchId, String unit, int quantity, double price) {
        this.productId = productId;
        this.batchId = batchId;
        this.unit = unit;
        this.quantity = quantity;
        this.price = price;
        this.totalPrice = (double) quantity * price; 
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
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
}