package com.ecommerce;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "123456";
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("密码: " + rawPassword);
        System.out.println("加密后: " + encodedPassword);
        System.out.println("验证: " + encoder.matches(rawPassword, encodedPassword));
    }
}
