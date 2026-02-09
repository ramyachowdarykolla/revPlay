package com.revplay.app;

import com.revplay.model.User;
import com.revplay.service.UserService;
import java.util.Scanner;
import java.util.regex.Pattern;

public class RevPlayApp {

    private static UserService userService = new UserService();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Welcome to RevPlay ===");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Forgot Password");
            System.out.println("4. Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> loginFlow();
                case "2" -> registerFlow();
                case "3" -> userService.forgotPassword();
                case "4" -> {
                    System.out.println("Exiting... Bye!");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice! Enter 1, 2, 3, or 4.");
            }
        }
    }

    private static void loginFlow() {
        System.out.println("\n=== Login ===");

        System.out.print("Email: ");
        String email = sc.nextLine().trim();

        System.out.print("Password: ");
        String password = sc.nextLine().trim();

        if (email.isEmpty() || password.isEmpty()) {
            System.out.println("Email and password cannot be empty!");
            return;
        }

        User user = userService.login(email, password);
        if (user == null) {
            System.out.println("Invalid credentials! Check email/password.");
            return;
        }

        System.out.println("Welcome " + user.getName() + " (" + user.getRole() + ")");

        if (user.getRole().equalsIgnoreCase("ARTIST")) {
            // Create artist profile if it does not exist
            userService.handleArtist(user);

            // ✅ Go to artist menu instead of user menu
            ArtistMenu.showMenu(user);
        } else {
            // Regular user
            UserMenu.showMenu(user);
        }
    }


    private static void registerFlow() {
        System.out.println("\n=== Register ===");

        String name;
        do {
            System.out.print("Name: ");
            name = sc.nextLine().trim();
            if (name.isEmpty()) System.out.println("Name cannot be empty!");
        } while (name.isEmpty());

        String email;
        do {
            System.out.print("Email: ");
            email = sc.nextLine().trim();
            if (!isValidEmail(email)) {
                System.out.println("Invalid email format!");
                email = "";
            } else if (userService.isEmailExist(email)) {
                System.out.println("Email already exists!");
                email = "";
            }
        } while (email.isEmpty());

        String password;
        do {
            System.out.print("Password: ");
            password = sc.nextLine().trim();
            if (password.isEmpty()) System.out.println("Password cannot be empty!");
        } while (password.isEmpty());

        String role;
        do {
            System.out.print("Role (USER/ARTIST): ");
            role = sc.nextLine().trim().toUpperCase();
            if (!role.equals("USER") && !role.equals("ARTIST")) {
                System.out.println("Role must be USER or ARTIST!");
                role = "";
            }
        } while (role.isEmpty());

        String sq;
        do {
            System.out.print("Security Question: ");
            sq = sc.nextLine().trim();
            if (sq.isEmpty()) System.out.println("Cannot be empty!");
        } while (sq.isEmpty());

        String sa;
        do {
            System.out.print("Security Answer: ");
            sa = sc.nextLine().trim();
            if (sa.isEmpty()) System.out.println("Cannot be empty!");
        } while (sa.isEmpty());

        String hint;
        do {
            System.out.print("Password Hint: ");
            hint = sc.nextLine().trim();
            if (hint.isEmpty()) System.out.println("Cannot be empty!");
        } while (hint.isEmpty());

        User user = new User(0, name, email, password, role, sq, sa, hint, new java.util.Date());
        if (userService.register(user)) {
            System.out.println("Registration successful! You can now login.");
        } else {
            System.out.println("Registration failed. Try again.");
        }
    }

    private static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) return false;
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return Pattern.matches(regex, email);
    }
}
