package model;

public class Employee {
    private String employeeId;
    private String username;
    private String password;
    private String fullName;
    private String phone; // Bổ sung thuộc tính Số điện thoại
    private String role;

    public Employee() {}

    // Getter và Setter cho các thuộc tính cũ
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    // Bổ sung Getter/Setter cho Phone
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}