package com.revplay.util; // or com.revplay.app

import java.sql.Connection;

public class test {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn != null) {
                System.out.println("DB Connection successful!");
            } else {
                System.out.println("Failed to connect!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
