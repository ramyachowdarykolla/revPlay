package com.revplay.service;

import com.revplay.dao.UserDAO;
import com.revplay.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Scanner;

public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);

    private final UserDAO userDAO = new UserDAO();
    private final ArtistService artistService = new ArtistService(); // Artist profile logic

    // ---------------- LOGIN ----------------
    public User login(String email, String password) {
        logger.info("Attempting login for email: {}", email);
        User user = userDAO.login(email, password);
        if (user != null) {
            logger.info("Login successful for user: {}", user.getName());
        } else {
            logger.warn("Login failed for email: {}", email);
        }
        return user;
    }

    // ---------------- REGISTER ----------------
    public boolean register(User user) {
        logger.info("Attempting registration for email: {}", user.getEmail());
        boolean success = userDAO.register(user);
        if (success) {
            logger.info("Registration successful for user: {}", user.getName());
        } else {
            logger.warn("Registration failed for email: {}", user.getEmail());
        }
        return success;
    }

    // ---------------- CHECK IF EMAIL EXISTS ----------------
    public boolean isEmailExist(String email) {
        boolean exists = userDAO.isEmailExist(email);
        logger.info("Checked if email exists [{}]: {}", email, exists);
        return exists;
    }

    // ---------------- ARTIST HANDLING ----------------
    public void handleArtist(User user) {
        logger.info("Handling artist-related actions for user: {}", user.getName());
        artistService.handleArtist(user);
    }

    // ---------------- SHOW PROFILE ----------------
    public void showUserProfile(User user) {
        logger.info("Showing profile for user: {}", user.getName());
        System.out.println("\n=== Profile ===");
        System.out.println("ID    : " + user.getUserId());
        System.out.println("Name  : " + user.getName());
        System.out.println("Email : " + user.getEmail());
        System.out.println("Role  : " + user.getRole());
        System.out.println("Joined: " + user.getCreatedAt());

        if ("ARTIST".equalsIgnoreCase(user.getRole())) {
            artistService.showArtistProfile(user.getUserId());
        }
    }

    // ---------------- CHANGE PASSWORD ----------------
    public void changePassword(User user) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter current password: ");
        String current = sc.nextLine();

        if (!current.equals(user.getPassword())) {
            System.out.println("Incorrect current password!");
            logger.warn("User [{}] entered incorrect current password", user.getName());
            return;
        }

        System.out.print("Enter new password: ");
        String newPass = sc.nextLine();

        System.out.print("Confirm new password: ");
        String confirm = sc.nextLine();

        if (!newPass.equals(confirm)) {
            System.out.println("Passwords do not match!");
            logger.warn("User [{}] password confirmation does not match", user.getName());
            return;
        }

        if (userDAO.updatePassword(user.getUserId(), newPass)) {
            user.setPassword(newPass);
            System.out.println("Password updated successfully!");
            logger.info("User [{}] updated password successfully", user.getName());
        } else {
            System.out.println("Failed to update password. Try again.");
            logger.error("Failed to update password for user [{}]", user.getName());
        }
    }

    // ---------------- FORGOT PASSWORD ----------------
    public void forgotPassword() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter your registered email: ");
        String email = sc.nextLine();

        if (!userDAO.isEmailExist(email)) {
            System.out.println("Email not registered!");
            logger.warn("Forgot password attempted for unregistered email: {}", email);
            return;
        }

        String question = userDAO.getSecurityQuestion(email);
        System.out.println("Security Question: " + question);

        System.out.print("Answer: ");
        String answer = sc.nextLine();

        if (!userDAO.verifySecurityAnswer(email, answer)) {
            System.out.println("Incorrect answer!");
            logger.warn("Incorrect security answer for email: {}", email);
            return;
        }

        System.out.print("Enter new password: ");
        String newPass = sc.nextLine();

        if (userDAO.updatePasswordByEmail(email, newPass)) {
            System.out.println("Password reset successful! You can now login.");
            logger.info("Password reset successful for email: {}", email);
        } else {
            System.out.println("Failed to reset password. Try again.");
            logger.error("Failed to reset password for email: {}", email);
        }
    }
}
