package com.courseregistration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DBUpdate {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/course_registration";
        String user = "root";
        String password = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password);
                Statement stmt = conn.createStatement()) {

            // 1. Add column (might fail if exists, but we catch it)
            try {
                stmt.executeUpdate("ALTER TABLE students ADD COLUMN role VARCHAR(20) DEFAULT 'STUDENT'");
                System.out.println("Column 'role' added.");
            } catch (Exception e) {
                System.out.println("Column 'role' might already exist or error: " + e.getMessage());
            }

            // 2. Insert Admin
            // We'll use a simple delete-insert strategy to ensure cleanslate for this user
            stmt.executeUpdate("DELETE FROM students WHERE email = 'admin@gmail.com'");
            stmt.executeUpdate(
                    "INSERT INTO students (name, email, password, role) VALUES ('Admin', 'admin@gmail.com', 'admin@1234', 'ADMIN')");
            System.out.println("Admin user created successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
