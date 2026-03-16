package model;

import java.math.BigDecimal;

public class Category {
    private String id;
    private String name;
    // Bổ sung thêm trường mô tả công dụng chính
    private String description; 
    private BigDecimal profitMargin;

    public Category() {}

    
    public Category(String id, String name, String description,BigDecimal profitMargin ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.profitMargin = profitMargin;
    }

    // Constructor phụ cho trường hợp chỉ lấy ID và Tên (nếu cần)
    public Category(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // Thêm Getter và Setter cho Description
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public BigDecimal getProfitMargin() { return profitMargin; }
    public void setProfitMargin(BigDecimal profitMargin) { this.profitMargin = profitMargin; }
}