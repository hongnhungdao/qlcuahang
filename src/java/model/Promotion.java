package model;

import java.math.BigDecimal;
import java.sql.Date;


public class Promotion {
    private int promoId;           // MaKhuyenMai
    private String promoName;      // TenChuongTrinh
    private String targetLevel;    // HangThanhVien (Bac, Vang, KimCuong)
    private Date startDate;        // NgayBatDau
    private Date endDate;          // NgayKetThuc
    private String giftDescription; // MoTaQuaTang
    private boolean active;        // TrangThai
    private String employeeId;     // MaNV (Khóa ngoại)
    private String employeeName;   // HoTen (Lấy từ bảng nhanvien để hiển thị)
    private BigDecimal minAmount;   // SoTienToiThieu
    private int discountPercent;    // PhanTramGiam
    
    public Promotion() {}

    public int getPromoId() {
        return promoId;
    }

    public void setPromoId(int promoId) {
        this.promoId = promoId;
    }

    public String getPromoName() {
        return promoName;
    }

    public void setPromoName(String promoName) {
        this.promoName = promoName;
    }

    public String getTargetLevel() {
        return targetLevel;
    }

    public void setTargetLevel(String targetLevel) {
        this.targetLevel = targetLevel;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
    

    public String getGiftDescription() {
        return giftDescription;
    }

    public void setGiftDescription(String giftDescription) {
        this.giftDescription = giftDescription;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
    }
    
}