package cn.edu.zjut.oss.userservice.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.security.SecureRandom;

/**
 * 密码生成器工具类
 * 
 * 用于生成随机密码和 BCrypt 加密后的密码
 * 
 * @author OSS-View Team
 */
public class PasswordGenerator {
    
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int DEFAULT_LENGTH = 10;
    private static final SecureRandom random = new SecureRandom();
    
    /**
     * 生成随机密码
     * 
     * @return 随机密码字符串
     */
    public static String generatePassword() {
        return generatePassword(DEFAULT_LENGTH);
    }
    
    /**
     * 生成指定长度的随机密码
     * 
     * @param length 密码长度
     * @return 随机密码字符串
     */
    public static String generatePassword(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }
    
    /**
     * 主方法：生成并打印加密后的密码
     */
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 测试随机密码生成
        System.out.println("Random password: " + generatePassword());
        System.out.println();
        
        String admin123 = encoder.encode("admin123");
        String user123 = encoder.encode("user123");
        
        System.out.println("admin123 BCrypt hash (" + admin123.length() + " chars):");
        System.out.println(admin123);
        System.out.println();
        System.out.println("user123 BCrypt hash (" + user123.length() + " chars):");
        System.out.println(user123);
        System.out.println();
        System.out.println("SQL UPDATE statements:");
        System.out.println("UPDATE sys_user SET password = '" + admin123 + "' WHERE username = 'admin';");
        System.out.println("UPDATE sys_user SET password = '" + user123 + "' WHERE username = 'user';");
    }
}
