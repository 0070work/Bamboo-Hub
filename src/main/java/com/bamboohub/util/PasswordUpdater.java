package com.bamboohub.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PasswordUpdater {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // Generate new encrypted passwords
        String adminPassword = encoder.encode("admin123");
        String userPassword = encoder.encode("user123");
        
        System.out.println("Admin password (admin123): " + adminPassword);
        System.out.println("User password (user123): " + userPassword);
        
        // Update passwords in database
        updatePasswords(adminPassword, userPassword);
    }
    
    private static void updatePasswords(String adminPassword, String userPassword) {
        String url = "jdbc:mysql://localhost:3306/BambooHub?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true&useAffectedRows=true";
        String username = "root";
        String password = "123456";
        
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            // Update admin password
            String updateAdminSql = "UPDATE user SET password = ? WHERE username = 'admin'";
            try (PreparedStatement pstmt = conn.prepareStatement(updateAdminSql)) {
                pstmt.setString(1, adminPassword);
                int rowsAffected = pstmt.executeUpdate();
                System.out.println("Updated admin password: " + rowsAffected + " rows");
            }
            
            // Update user passwords
            String updateUserSql = "UPDATE user SET password = ? WHERE role = 'user'";
            try (PreparedStatement pstmt = conn.prepareStatement(updateUserSql)) {
                pstmt.setString(1, userPassword);
                int rowsAffected = pstmt.executeUpdate();
                System.out.println("Updated user passwords: " + rowsAffected + " rows");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
