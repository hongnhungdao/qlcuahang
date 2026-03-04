///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// *

package model;

public class Customer {
    private String customerId;    // maKH
    private String fullName;      // hoTen
    private String phone;         // soDienThoai
    private String address;       // diaChi
    private double totalPurchase; // TongChiTieu (Vĩnh viễn - Hiện ở Cập nhật thông tin)
    private double yearlyPoints;  // DiemXepHang (Theo năm - Hiện ở Tra cứu hạng)
    private String rank;          // HangThanhVien (Vàng, Bạc, Đồng)
    private int updatedYear;      // NamCapNhat

    public Customer() {}

    // Constructor đầy đủ để dùng trong DAO
    public Customer(String customerId, String fullName, String phone, String address, 
                    double totalPurchase, double yearlyPoints, String rank, int updatedYear) {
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

    public double getTotalPurchase() { return totalPurchase; }
    public void setTotalPurchase(double totalPurchase) { this.totalPurchase = totalPurchase; }

    public double getYearlyPoints() { return yearlyPoints; }
    public void setYearlyPoints(double yearlyPoints) { this.yearlyPoints = yearlyPoints; }

    public String getRank() { return rank; }
    public void setRank(String rank) { this.rank = rank; }

    public int getUpdatedYear() { return updatedYear; }
    public void setUpdatedYear(int updatedYear) { this.updatedYear = updatedYear; }
}