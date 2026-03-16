package model;

public class Consultation {
    private String id;        // MaTV (e.g., TV110326001)
    private String employeeId; // MaNV
    private String question;   // CauHoi
    private String answer;     // NoiDungTV
    private String createdAt;  // NgayTV

    public Consultation() {}

    public Consultation(String id, String employeeId, String question, String answer, String createdAt) {
        this.id = id;
        this.employeeId = employeeId;
        this.question = question;
        this.answer = answer;
        this.createdAt = createdAt;
    }

    // Getters and Setters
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
}
