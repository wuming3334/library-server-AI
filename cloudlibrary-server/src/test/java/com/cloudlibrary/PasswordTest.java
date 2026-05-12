package com.cloudlibrary;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String storedHash = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        String inputPassword = "123456";
        
        boolean matches = encoder.matches(inputPassword, storedHash);
        
        System.out.println("存储的哈希: " + storedHash);
        System.out.println("输入的密码: " + inputPassword);
        System.out.println("匹配结果: " + matches);
        
        if (!matches) {
            System.out.println("\n密码不匹配！重新生成哈希:");
            String newHash = encoder.encode(inputPassword);
            System.out.println("新哈希: " + newHash);
        }
    }
}
