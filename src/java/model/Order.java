///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// */

package model;
import java.sql.Timestamp;

public class Order {
    private String orderId;      // maHD
    private Timestamp orderDate; // ngayBan
    private String customerId;   // maKH
    private String customerName; // hoTen (từ join table)
    private double totalAmount;  // tongTien
    private String promoGift;

    public Order() {}

    public Order(String orderId, Timestamp orderDate, String customerId, String customerName, double totalAmount, String promoGift) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.customerId = customerId;
        this.customerName = customerName;
        this.totalAmount = totalAmount;
        this.promoGift = promoGift;
    }

    // Getter và Setter
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public Timestamp getOrderDate() { return orderDate; }
    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getpromoGift() { return promoGift; }
    public void setpromoGift(String promoGift) { this.promoGift = promoGift; }
    
}