package cn.edu.zjut.oss.userservice.controller;

import cn.edu.zjut.oss.userservice.dto.Result;
import cn.edu.zjut.oss.userservice.entity.FileMetadata;
import cn.edu.zjut.oss.userservice.mapper.FileMetadataMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 文件统计控制器
 * 提供文件去重统计、存储空间优化等信息
 */
@RestController
@RequestMapping("/files/statistics")
public class FileStatisticsController {
    
    private final FileMetadataMapper fileMetadataMapper;
    
    public FileStatisticsController(FileMetadataMapper fileMetadataMapper) {
        this.fileMetadataMapper = fileMetadataMapper;
    }
    
    /**
     * 获取文件去重统计信息
     */
    @GetMapping("/deduplication")
    public Result<Map<String, Object>> getDeduplicationStatistics() {
        try {
            // 查询所有文件（包括已删除的，需要关闭逻辑删除）
            List<FileMetadata> allFiles = fileMetadataMapper.selectList(
                    new LambdaQueryWrapper<FileMetadata>().isNull(FileMetadata::getIsDeleted)
                            .or().eq(FileMetadata::getIsDeleted, 0)
                            .or().eq(FileMetadata::getIsDeleted, 1)
            );
            
            // 按哈希值分组统计
            Map<String, List<FileMetadata>> filesByHash = allFiles.stream()
                    .filter(f -> f.getIsDeleted() == 0)
                    .collect(Collectors.groupingBy(FileMetadata::getFileHash));
            
            // 计算统计数据
            long totalFiles = filesByHash.values().stream()
                    .mapToLong(List::size)
                    .sum();
            
            long uniqueFiles = filesByHash.size();
            
            long duplicatedFiles = totalFiles - uniqueFiles;
            
            long savedSpace = filesByHash.entrySet().stream()
                    .filter(entry -> entry.getValue().size() > 1)
                    .mapToLong(entry -> {
                        List<FileMetadata> files = entry.getValue();
                        long fileSize = files.get(0).getFileSize();
                        return fileSize * (files.size() - 1);
                    })
                    .sum();
            
            long totalSpace = allFiles.stream()
                    .filter(f -> f.getIsDeleted() == 0)
                    .mapToLong(FileMetadata::getFileSize)
                    .sum();
            
            long actualSpace = filesByHash.values().stream()
                    .mapToLong(files -> files.get(0).getFileSize())
                    .sum();
            
            // 查找重复最多的文件
            List<Map<String, Object>> topDuplicates = filesByHash.entrySet().stream()
                    .filter(entry -> entry.getValue().size() > 1)
                    .sorted((e1, e2) -> Integer.compare(e2.getValue().size(), e1.getValue().size()))
                    .limit(10)
                    .map(entry -> {
                        List<FileMetadata> files = entry.getValue();
                        Map<String, Object> item = new HashMap<>();
                        item.put("fileName", files.get(0).getFileName());
                        item.put("fileSize", files.get(0).getFileSize());
                        item.put("duplicateCount", files.size() - 1);
                        item.put("savedSpace", files.get(0).getFileSize() * (files.size() - 1));
                        item.put("fileHash", entry.getKey());
                        return item;
                    })
                    .collect(Collectors.toList());
            
            Map<String, Object> result = new HashMap<>();
            result.put("totalFiles", totalFiles);
            result.put("uniqueFiles", uniqueFiles);
            result.put("duplicatedFiles", duplicatedFiles);
            result.put("savedSpace", savedSpace);
            result.put("totalSpace", totalSpace);
            result.put("actualSpace", actualSpace);
            result.put("spaceUtilization", actualSpace * 100.0 / totalSpace);
            result.put("topDuplicates", topDuplicates);
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取存储空间统计
     */
    @GetMapping("/storage")
    public Result<Map<String, Object>> getStorageStatistics() {
        try {
            // 查询所有文件
            List<FileMetadata> allFiles = fileMetadataMapper.selectList(
                    new LambdaQueryWrapper<FileMetadata>().isNull(FileMetadata::getIsDeleted)
                            .or().eq(FileMetadata::getIsDeleted, 0)
                            .or().eq(FileMetadata::getIsDeleted, 1)
            );
            
            long activeFiles = allFiles.stream()
                    .filter(f -> f.getIsDeleted() == 0)
                    .count();
            
            long deletedFiles = allFiles.stream()
                    .filter(f -> f.getIsDeleted() == 1)
                    .count();
            
            long activeSpace = allFiles.stream()
                    .filter(f -> f.getIsDeleted() == 0)
                    .mapToLong(FileMetadata::getFileSize)
                    .sum();
            
            // 按文件类型分组
            Map<String, Long> spaceByType = allFiles.stream()
                    .filter(f -> f.getIsDeleted() == 0)
                    .collect(Collectors.groupingBy(
                            f -> f.getFileExt() != null ? f.getFileExt() : "unknown",
                            Collectors.summingLong(FileMetadata::getFileSize)
                    ));
            
            // 按用户分组
            Map<Long, Long> spaceByUser = allFiles.stream()
                    .filter(f -> f.getIsDeleted() == 0)
                    .collect(Collectors.groupingBy(
                            FileMetadata::getUserId,
                            Collectors.summingLong(FileMetadata::getFileSize)
                    ));
            
            Map<String, Object> result = new HashMap<>();
            result.put("activeFiles", activeFiles);
            result.put("deletedFiles", deletedFiles);
            result.put("activeSpace", activeSpace);
            result.put("spaceByType", spaceByType);
            result.put("spaceByUser", spaceByUser);
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取存储统计失败: " + e.getMessage());
        }
    }
}
