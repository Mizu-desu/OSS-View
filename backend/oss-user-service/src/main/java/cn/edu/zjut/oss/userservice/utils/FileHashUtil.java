package cn.edu.zjut.oss.userservice.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 文件哈希工具类
 * 用于计算文件的MD5哈希值，实现文件去重
 */
public class FileHashUtil {
    
    private static final char[] HEX_CHARS = "0123456789abcdef".toCharArray();
    
    /**
     * 计算MultipartFile的MD5哈希值
     * 
     * @param file 上传的文件
     * @return MD5哈希值（32位十六进制字符串）
     * @throws IOException 读取文件失败
     */
    public static String calculateMD5(MultipartFile file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            
            try (InputStream inputStream = file.getInputStream()) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    md.update(buffer, 0, bytesRead);
                }
            }
            
            byte[] digest = md.digest();
            return bytesToHex(digest);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }
    
    /**
     * 计算字节数组的MD5哈希值
     * 
     * @param data 字节数组
     * @return MD5哈希值（32位十六进制字符串）
     */
    public static String calculateMD5(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(data);
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }
    
    /**
     * 计算字符串的MD5哈希值
     * 
     * @param text 字符串
     * @return MD5哈希值（32位十六进制字符串）
     */
    public static String calculateMD5(String text) {
        return calculateMD5(text.getBytes());
    }
    
    /**
     * 计算File对象的MD5哈希值
     * 
     * @param file 文件对象
     * @return MD5哈希值（32位十六进制字符串）
     * @throws IOException 读取文件失败
     */
    public static String calculateMD5(File file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                
                while ((bytesRead = fis.read(buffer)) != -1) {
                    md.update(buffer, 0, bytesRead);
                }
            }
            
            byte[] digest = md.digest();
            return bytesToHex(digest);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }
    
    /**
     * 将字节数组转换为十六进制字符串
     * 
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            hexChars[i * 2] = HEX_CHARS[v >>> 4];
            hexChars[i * 2 + 1] = HEX_CHARS[v & 0x0F];
        }
        return new String(hexChars);
    }
    
    /**
     * 快速计算文件哈希值（用于大文件，只计算部分内容）
     * 读取文件的头部、中间和尾部各1MB的内容进行哈希计算
     * 
     * @param file 上传的文件
     * @return MD5哈希值
     * @throws IOException 读取文件失败
     */
    public static String calculateQuickMD5(MultipartFile file) throws IOException {
        long fileSize = file.getSize();
        
        // 如果文件小于3MB，直接计算完整哈希
        if (fileSize <= 3 * 1024 * 1024) {
            return calculateMD5(file);
        }
        
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            
            try (InputStream inputStream = file.getInputStream()) {
                int chunkSize = 1024 * 1024; // 1MB
                byte[] buffer = new byte[chunkSize];
                
                // 读取文件头部1MB
                int bytesRead = inputStream.read(buffer);
                if (bytesRead > 0) {
                    md.update(buffer, 0, bytesRead);
                }
                
                // 跳到文件中间
                long middlePos = (fileSize / 2) - (chunkSize / 2);
                if (middlePos > chunkSize) {
                    inputStream.skip(middlePos - chunkSize);
                    bytesRead = inputStream.read(buffer);
                    if (bytesRead > 0) {
                        md.update(buffer, 0, bytesRead);
                    }
                }
                
                // 跳到文件末尾
                long tailPos = fileSize - chunkSize;
                if (tailPos > middlePos + chunkSize) {
                    inputStream.skip(tailPos - middlePos - chunkSize);
                    bytesRead = inputStream.read(buffer);
                    if (bytesRead > 0) {
                        md.update(buffer, 0, bytesRead);
                    }
                }
            }
            
            byte[] digest = md.digest();
            return bytesToHex(digest);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }
}
