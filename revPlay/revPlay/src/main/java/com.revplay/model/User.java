package com.revplay.model;

import java.text.SimpleDateFormat;
import java.util.Date;

public class User {
    private int userId;
    private String name;
    private String email;
    private String password;
    private String role; // USER or ARTIST
    private String securityQuestion;
    private String securityAnswer;
    private String passwordHint;
    private Date createdAt;

    public User(int userId, String name, String email, String password, String role, String securityQuestion, String securityAnswer, String passwordHint) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.securityQuestion = securityQuestion;
        this.securityAnswer = securityAnswer;
        this.passwordHint = passwordHint;
    }

    public User(int userId, String name, String email, String password, String role,
                String securityQuestion, String securityAnswer, String passwordHint, Date createdAt) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.securityQuestion = securityQuestion;
        this.securityAnswer = securityAnswer;
        this.passwordHint = passwordHint;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getSecurityQuestion() { return securityQuestion; }
    public String getSecurityAnswer() { return securityAnswer; }
    public String getPasswordHint() { return passwordHint; }
    public Date getCreatedAt() { return createdAt; }

    public void setUserId(int userId) { this.userId = userId; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setSecurityQuestion(String securityQuestion) { this.securityQuestion = securityQuestion; }
    public void setSecurityAnswer(String securityAnswer) { this.securityAnswer = securityAnswer; }
    public void setPasswordHint(String passwordHint) { this.passwordHint = passwordHint; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    // ------------------ OVERRIDE toString ------------------
    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String created = createdAt != null ? sdf.format(createdAt) : "N/A";

        return "=== USER PROFILE ===\n" +
                "ID: " + userId + "\n" +
                "Name: " + name + "\n" +
                "Email: " + email + "\n" +
                "Role: " + role + "\n" +
                "Account Created: " + created + "\n" +
                "------------------------";
    }
}
