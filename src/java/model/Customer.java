///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// *

package model;

import java.math.BigDecimal;

public class Customer {
    private String customerId;    // maKH
    private String fullName;      // hoTen
    private String phone;         // soDienThoai
    private String address;       // diaChi
    private BigDecimal totalPurchase; // TongChiTieu (Vĩnh viễn - Hiện ở Cập nhật thông tin)
    private BigDecimal yearlyPoints;  // DiemXepHang (Theo năm - Hiện ở Tra cứu hạng)
    private String rank;          // HangThanhVien (Vàng, Bạc, Đồng)
    private int updatedYear;      // NamCapNhat

    public Customer() {}

    // Constructor đầy đủ để dùng trong DAO
    public Customer(String customerId, String fullName, String phone, String address, 
                    BigDecimal totalPurchase, BigDecimal yearlyPoints, String rank, int updatedYear) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.phone = phone;
        this.address = address;
        this.totalPurchase = totalPurchase;
        this.yearlyPoints = yearlyPoints;
        this.rank = rank;
        this.updatedYear = updatedYear;
    }

    // Getter và Setter
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public BigDecimal getTotalPurchase() { return totalPurchase; }
    public void setTotalPurchase(BigDecimal totalPurchase) { this.totalPurchase = totalPurchase; }

    public BigDecimal getYearlyPoints() { return yearlyPoints; }
    public void setYearlyPoints(BigDecimal yearlyPoints) { this.yearlyPoints = yearlyPoints; }

    public String getRank() { return rank; }
    public void setRank(String rank) { this.rank = rank; }

    public int getUpdatedYear() { return updatedYear; }
    public void setUpdatedYear(int updatedYear) { this.updatedYear = updatedYear; }
}