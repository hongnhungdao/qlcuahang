//
//package model;
//
//public class OrderDetail {
//    private String maThuoc;
//    private String tenThuoc;
//    private String maLo;
//    private String donViTinh;
//    private int soLuongBan;
//    private double giaBan;
//    private double thanhTien;
//
//    // BẮT BUỘC 1: Hàm khởi tạo không tham số cho OrderDAO
//    public OrderDetail() {}
//
//    // BẮT BUỘC 2: Hàm khởi tạo 5 tham số cho OrderServlet dòng 197
//    public OrderDetail(String maThuoc, String maLo, String donViTinh, int soLuongBan, double giaBan) {
//        this.maThuoc = maThuoc;
//        this.maLo = maLo;
//        this.donViTinh = donViTinh;
//        this.soLuongBan = soLuongBan;
//        this.giaBan = giaBan;
//        this.thanhTien = (double) soLuongBan * giaBan; 
//    }
//
//    // CÁC HÀM SETTER ĐỂ HẾT LỖI GẠCH ĐỎ
//    public void setMaThuoc(String maThuoc) { this.maThuoc = maThuoc; }
//    public void setTenThuoc(String tenThuoc) { this.tenThuoc = tenThuoc; }
//    public void setMaLo(String maLo) { this.maLo = maLo; }
//    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }
//    public void setSoLuongBan(int soLuongBan) { this.soLuongBan = soLuongBan; }
//    public void setGiaBan(double giaBan) { this.giaBan = giaBan; }
//    public void setThanhTien(double thanhTien) { this.thanhTien = thanhTien; }
//
//    // CÁC HÀM GETTER ĐỂ HIỂN THỊ DỮ LIỆU
//    public String getMaThuoc() { return maThuoc; }
//    public String getTenThuoc() { return tenThuoc; }
//    public String getMaLo() {return maLo;}
//    public String getDonViTinh() { return donViTinh; }
//    public int getSoLuongBan() { return soLuongBan; }
//    public double getGiaBan() { return giaBan; }
//    public double getThanhTien() { return thanhTien; }
//}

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