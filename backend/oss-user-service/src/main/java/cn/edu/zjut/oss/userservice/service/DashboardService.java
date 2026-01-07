package cn.edu.zjut.oss.userservice.service;

import cn.edu.zjut.oss.userservice.entity.FileMetadata;
import cn.edu.zjut.oss.userservice.entity.User;
import cn.edu.zjut.oss.userservice.mapper.FileMetadataMapper;
import cn.edu.zjut.oss.userservice.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 仪表盘服务类
 * 
 * 提供管理员仪表盘数据统计功能
 * 
 * @author OSS-View Team
 */
@Service
public class DashboardService {
    
    private final UserMapper userMapper;
    private final FileMetadataMapper fileMetadataMapper;
    
    public DashboardService(UserMapper userMapper, FileMetadataMapper fileMetadataMapper) {
        this.userMapper = userMapper;
        this.fileMetadataMapper = fileMetadataMapper;
    }
    
    /**
     * 获取系统统计信息
     * 
     * @return 统计数据
     */
    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 用户总数
        Long totalUsers = userMapper.selectCount(null);
        stats.put("totalUsers", totalUsers);
        
        // 今日新增用户
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        Long todayNewUsers = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .ge(User::getCreateTime, todayStart)
        );
        stats.put("todayNewUsers", todayNewUsers);
        
        // 文件总数（逻辑未删除）
        Long totalFiles = fileMetadataMapper.selectCount(null);
        stats.put("totalFiles", totalFiles);
        
        // 今日上传文件数
        Long todayNewFiles = fileMetadataMapper.selectCount(
                new LambdaQueryWrapper<FileMetadata>()
                        .ge(FileMetadata::getUploadTime, todayStart)
        );
        stats.put("todayNewFiles", todayNewFiles);
        
        // 总存储大小（字节）
        List<FileMetadata> allFiles = fileMetadataMapper.selectList(null);
        long totalStorage = allFiles.stream()
                .mapToLong(FileMetadata::getFileSize)
                .sum();
        stats.put("totalStorage", totalStorage);
        
        // 物理存储大小（去重后）- 通过 fileHash 去重计算
        long physicalStorage = allFiles.stream()
                .collect(HashMap<String, FileMetadata>::new,
                        (map, file) -> map.putIfAbsent(file.getFileHash(), file),
                        HashMap::putAll)
                .values().stream()
                .mapToLong(FileMetadata::getFileSize)
                .sum();
        stats.put("physicalStorage", physicalStorage);
        
        // 去重节省空间
        stats.put("savedStorage", totalStorage - physicalStorage);
        
        // 去重率（百分比）
        double deduplicationRate = totalStorage > 0 
                ? (double) (totalStorage - physicalStorage) / totalStorage * 100 
                : 0;
        stats.put("deduplicationRate", Math.round(deduplicationRate * 100) / 100.0);
        
        // 计算所有用户的总使用量和总配额
        List<User> allUsers = userMapper.selectList(null);
        long totalUsedStorage = totalStorage;  // 等同于 totalStorage
        long totalQuota = allUsers.stream()
                .mapToLong(user -> user.getStorageQuota() != null ? user.getStorageQuota() : 0)
                .sum();
        
        stats.put("totalUsedStorage", totalUsedStorage);
        stats.put("totalQuota", totalQuota);
        
        return stats;
    }
    
    /**
     * 获取用户增长趋势（最近7天）
     * 
     * @return 用户增长数据
     */
    public Map<String, Object> getUserGrowthTrend() {
        Map<String, Object> result = new HashMap<>();
        
        List<String> dates = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        // 统计最近7天的新增用户
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);
            
            Long count = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .ge(User::getCreateTime, dayStart)
                            .le(User::getCreateTime, dayEnd)
            );
            
            dates.add(date.format(formatter));
            counts.add(count);
        }
        
        result.put("dates", dates);
        result.put("counts", counts);
        
        return result;
    }
    
    /**
     * 获取存储使用情况
     * 
     * @return 存储统计数据
     */
    public Map<String, Object> getStorageStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 按用户统计存储使用（Top 10）
        List<FileMetadata> allFiles = fileMetadataMapper.selectList(null);
        
        Map<Long, Long> userStorageMap = new HashMap<>();
        Map<Long, String> userNameMap = new HashMap<>();
        
        for (FileMetadata file : allFiles) {
            Long userId = file.getUserId();
            userStorageMap.merge(userId, file.getFileSize(), Long::sum);
            
            // 获取用户名（这里可以优化为批量查询）
            if (!userNameMap.containsKey(userId)) {
                User user = userMapper.selectById(userId);
                if (user != null) {
                    userNameMap.put(userId, user.getUsername());
                }
            }
        }
        
        // 按存储大小排序，取前10
        List<Map<String, Object>> topUsers = new ArrayList<>();
        userStorageMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> {
                    Map<String, Object> userInfo = new HashMap<>();
                    userInfo.put("userId", entry.getKey());
                    userInfo.put("username", userNameMap.get(entry.getKey()));
                    userInfo.put("storage", entry.getValue());
                    topUsers.add(userInfo);
                });
        
        stats.put("topUsers", topUsers);
        
        return stats;
    }
    
    /**
     * 获取文件类型分布
     * 
     * @return 文件类型统计
     */
    public Map<String, Object> getFileTypeDistribution() {
        Map<String, Object> result = new HashMap<>();
        
        List<FileMetadata> allFiles = fileMetadataMapper.selectList(null);
        
        // 按文件类型分类统计
        Map<String, Integer> typeCountMap = new HashMap<>();
        Map<String, Long> typeSizeMap = new HashMap<>();
        
        for (FileMetadata file : allFiles) {
            String fileType = getFileType(file.getFileName());
            
            typeCountMap.merge(fileType, 1, Integer::sum);
            typeSizeMap.merge(fileType, file.getFileSize(), Long::sum);
        }
        
        // 转换为列表格式
        List<Map<String, Object>> typeList = new ArrayList<>();
        typeCountMap.forEach((type, count) -> {
            Map<String, Object> typeInfo = new HashMap<>();
            typeInfo.put("type", type);
            typeInfo.put("count", count);
            typeInfo.put("size", typeSizeMap.get(type));
            typeList.add(typeInfo);
        });
        
        // 按数量排序
        typeList.sort((a, b) -> ((Integer) b.get("count")).compareTo((Integer) a.get("count")));
        
        result.put("types", typeList);
        
        return result;
    }
    
    /**
     * 根据文件名获取文件类型
     * 
     * @param fileName 文件名
     * @return 文件类型
     */
    private String getFileType(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "其他";
        }
        
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        
        // 图片类型
        if (Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp", "svg").contains(extension)) {
            return "图片";
        }
        // 视频类型
        if (Arrays.asList("mp4", "avi", "mov", "wmv", "flv", "mkv").contains(extension)) {
            return "视频";
        }
        // 音频类型
        if (Arrays.asList("mp3", "wav", "flac", "aac", "ogg", "m4a").contains(extension)) {
            return "音频";
        }
        // 文档类型
        if (Arrays.asList("doc", "docx", "pdf", "txt", "xls", "xlsx", "ppt", "pptx").contains(extension)) {
            return "文档";
        }
        // 压缩包
        if (Arrays.asList("zip", "rar", "7z", "tar", "gz").contains(extension)) {
            return "压缩包";
        }
        // 代码文件
        if (Arrays.asList("java", "js", "py", "cpp", "c", "h", "go", "rs", "vue", "html", "css").contains(extension)) {
            return "代码";
        }
        
        return "其他";
    }
}
