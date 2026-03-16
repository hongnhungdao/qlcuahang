package model;

import java.sql.Timestamp;
import java.util.List;
import java.math.BigDecimal;

public class Import {
    private String id;                // mapn
    private Timestamp importDate;   // ngaynhap
    private BigDecimal totalAmount;    // tongtien
    private String supplierName;   // tenncc (lấy từ JOIN)
    private String creator;
  
    
    // Một phiếu nhập chứa nhiều chi tiết thuốc
    private List<ImportDetail> details;

    public Import() {}

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Timestamp getImportDate() { return importDate; }
    public void setImportDate(Timestamp importDate) { this.importDate = importDate; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public List<ImportDetail> getDetails() { return details; }
    public void setDetails(List<ImportDetail> details) { this.details = details; }
    
    public String getCreator() {return creator;}
    public void setCreator(String creator) {this.creator = creator;}

}