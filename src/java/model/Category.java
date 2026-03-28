package model;

public class Category {
    private String id;           // MaDM
    private String name;         // TenLoai
    private int profitMargin;    // TiLeLoiNhuan (Kiểu int)
    private String description;  // CongDungChinh

    public Category() {}

    // Constructor theo đúng thứ tự trong ảnh Database bạn gửi
    public Category(String id, String name, int profitMargin, String description) {
        this.id = id;
        this.name = name;
        this.profitMargin = profitMargin;
        this.description = description;
    }

    // Getter và Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getProfitMargin() { return profitMargin; }
    public void setProfitMargin(int profitMargin) { this.profitMargin = profitMargin; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}