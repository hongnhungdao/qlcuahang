package model;

public class Consultation {
    private String id;
    private String employeeId;
    private String question;
    private String answer;
    private String createdAt;
    private String image; // Thêm thuộc tính này để lưu chuỗi Base64

    public Consultation() {}

    // Constructor đầy đủ 6 tham số
    public Consultation(String id, String employeeId, String question, String answer, String createdAt, String image) {
        this.id = id;
        this.employeeId = employeeId;
        this.question = question;
        this.answer = answer;
        this.createdAt = createdAt;
        this.image = image;
    }

    // Getter và Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}