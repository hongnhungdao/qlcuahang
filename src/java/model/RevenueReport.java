/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Model class đại diện cho một hàng trong báo cáo doanh thu
 */
public class RevenueReport {
    private String orderId;        // Mã hóa đơn (MaHD)
    private Timestamp orderDate;   // Ngày bán (NgayBan)
    private BigDecimal totalAmount; // Tổng tiền (TongTien)
    private String employeeName;   // Tên nhân viên (HoTen từ bảng nhanvien)
    private String customerName;   // Tên khách hàng (HoTen từ bảng khachhang)

    // Constructor mặc định
    public RevenueReport() {
    }

    // Constructor đầy đủ tham số (tùy chọn)
    public RevenueReport(String orderId, Timestamp orderDate, BigDecimal totalAmount, String employeeName, String customerName) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.employeeName = employeeName;
        this.customerName = customerName;
    }

    // --- GETTER VÀ SETTER ---
    
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
}