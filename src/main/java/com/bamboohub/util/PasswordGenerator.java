package com.bamboohub.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // Generate admin password
        String adminPassword = encoder.encode("admin123");
        System.out.println("Admin password (admin123): " + adminPassword);
        
        // Generate user password
        String userPassword = encoder.encode("user123");
        System.out.println("User password (user123): " + userPassword);
    }
}
