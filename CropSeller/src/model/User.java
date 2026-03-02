package model;

public class User {

    private int userId;
    private String name;
    private String email;
    private String role;
    private String phone;
    private String password;

    // Constructor for registration
    public User(String name, String email, String role, String phone, String password) {
        this.name = name;
        this.email = email;
        this.role = role;
        this.phone = phone;
        this.password = password;
    }

    // Constructor for login (with ID)
    public User(int userId, String name, String email, String role, String phone, String password) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.phone = phone;
        this.password = password;
    }

    // Getters
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
}