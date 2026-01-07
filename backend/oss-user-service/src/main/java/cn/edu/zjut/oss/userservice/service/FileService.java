package cn.edu.zjut.oss.userservice.service;

import cn.edu.zjut.oss.userservice.dto.ChunkCheckResponse;
import cn.edu.zjut.oss.userservice.dto.ChunkMergeRequest;
import cn.edu.zjut.oss.userservice.dto.ChunkUploadRequest;
import cn.edu.zjut.oss.userservice.entity.FileMetadata;
import cn.edu.zjut.oss.userservice.entity.User;
import cn.edu.zjut.oss.userservice.mapper.FileMetadataMapper;
import cn.edu.zjut.oss.userservice.mapper.UserMapper;
import cn.edu.zjut.oss.userservice.utils.FileHashUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 文件管理服务类
 * 
 * 提供文件存储的核心业务逻辑，包括：
 * 1. 文件上传/下载/删除
 * 2. 文件去重：基于MD5的全局去重，节省存储空间
 * 3. 大文件分片上传：支持秒传、断点续传
 * 4. 引用计数删除：只有没有引用时才删除物理文件
 * 
 * @author OSS-View Team
 */
@Service
public class FileService {
    
    private static final Logger logger = LoggerFactory.getLogger(FileService.class);
    
    /**
     * 文件上传路径，从配置文件读取
     */
    @Value("${file.upload.path}")
    private String uploadPath;
    
    private final FileMetadataMapper fileMetadataMapper;
    private final UserMapper userMapper;
    
    /**
     * 构造函数 - 依赖注入
     */
    public FileService(FileMetadataMapper fileMetadataMapper, UserMapper userMapper) {
        this.fileMetadataMapper = fileMetadataMapper;
        this.userMapper = userMapper;
    }
    
    /**
     * 获取文件列表（分页查询）
     * 
     * @param userId 用户ID，只查询该用户的文件
     * @param page 页码，从1开始
     * @param pageSize 每页大小
     * @param keyword 搜索关键词，支持文件名模糊查询
     * @return 包含文件列表、总数、分页信息的Map
     */
    public Map<String, Object> getFileList(Long userId, Integer page, Integer pageSize, String keyword) {
        // 创建 MyBatis-Plus 分页对象
        Page<FileMetadata> pageParam = new Page<>(page, pageSize);
        
        // 构建查询条件
        LambdaQueryWrapper<FileMetadata> queryWrapper = new LambdaQueryWrapper<>();
        
        // 如果 userId 不为 null，添加用户ID过滤条件（管理员传null时查询所有）
        if (userId != null) {
            queryWrapper.eq(FileMetadata::getUserId, userId);
        }
        
        // 如果提供了搜索关键词，进行模糊查询
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.like(FileMetadata::getFileName, keyword);
        }
        
        // 按上传时间降序排列
        queryWrapper.orderByDesc(FileMetadata::getUploadTime);
        
        // 执行分页查询（@TableLogic 会自动过滤 isDeleted=1 的记录）
        Page<FileMetadata> filePage = fileMetadataMapper.selectPage(pageParam, queryWrapper);
        
        // 封装返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("list", filePage.getRecords());           // 当前页数据
        result.put("total", filePage.getTotal());            // 总记录数
        result.put("currentPage", page);                     // 当前页码
        result.put("pageSize", pageSize);                   // 每页大小
        
        return result;
    }
    
    public FileMetadata uploadFile(MultipartFile file, Long userId) throws IOException {
        // 1. 检查用户存储容量
        checkStorageQuota(userId, file.getSize());
        
        // 2. 计算文件MD5哈希值
        String fileHash = FileHashUtil.calculateMD5(file);
        logger.info("上传文件: {}, 大小: {} bytes, MD5: {}", file.getOriginalFilename(), file.getSize(), fileHash);
        
        // 检查是否存在相同哈希值的文件（全局去重）
        FileMetadata existingFile = fileMetadataMapper.selectOne(
                new LambdaQueryWrapper<FileMetadata>()
                        .eq(FileMetadata::getFileHash, fileHash)
                        .last("LIMIT 1")
        );
        
        if (existingFile != null) {
            // 文件已存在，创建新的元数据记录但复用物理文件
            logger.info("检测到重复文件，复用已存在的物理文件: {}", existingFile.getStoragePath());
            
            // 创建新的元数据记录，指向同一个物理文件
            FileMetadata metadata = new FileMetadata();
            metadata.setFileId(UUID.randomUUID().toString().replace("-", ""));
            metadata.setFileName(file.getOriginalFilename());
            metadata.setFileSize(file.getSize());
            metadata.setFileType(file.getContentType());
            
            String originalFilename = file.getOriginalFilename();
            String fileExt = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExt = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            metadata.setFileExt(fileExt);
            metadata.setFileHash(fileHash);
            metadata.setStoragePath(existingFile.getStoragePath()); // 复用已存在的物理路径
            metadata.setUserId(userId);
            
            fileMetadataMapper.insert(metadata);
            logger.info("文件去重成功，节省存储空间: {} bytes", file.getSize());
            return metadata;
        }
        
        // 文件不存在，需要保存物理文件
        logger.info("新文件，开始保存物理文件");
        
        // 创建上传目录
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        String originalFilename = file.getOriginalFilename();
        String fileExt = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExt = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        // 使用MD5哈希值作为文件名，确保唯一性
        String fileName = fileHash + fileExt;
        String filePath = uploadPath + File.separator + fileName;
        
        // 保存文件
        Path path = Paths.get(filePath);
        Files.write(path, file.getBytes());
        logger.info("物理文件保存成功: {}", filePath);
        
        // 保存元数据
        FileMetadata metadata = new FileMetadata();
        metadata.setFileId(UUID.randomUUID().toString().replace("-", ""));
        metadata.setFileName(originalFilename);
        metadata.setFileSize(file.getSize());
        metadata.setFileType(file.getContentType());
        metadata.setFileExt(fileExt);
        metadata.setFileHash(fileHash);
        metadata.setStoragePath(filePath);
        metadata.setUserId(userId);
        
        fileMetadataMapper.insert(metadata);
        logger.info("文件元数据保存成功，文件ID: {}", metadata.getFileId());
        return metadata;
    }
    
    public void deleteFile(String fileId, Long userId) {
        FileMetadata metadata = fileMetadataMapper.selectOne(
                new LambdaQueryWrapper<FileMetadata>()
                        .eq(FileMetadata::getFileId, fileId)
        );
        
        if (metadata == null) {
            throw new RuntimeException("文件不存在");
        }
        
        if (!metadata.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此文件");
        }
        
        // 标记元数据为已删除（MyBatis-Plus 的 deleteById 会自动处理逻辑删除）
        fileMetadataMapper.deleteById(metadata.getId());
        logger.info("文件元数据删除成功，文件ID: {}", fileId);
        
        // 检查是否还有其他引用
        String fileHash = metadata.getFileHash();
        Long referenceCount = fileMetadataMapper.selectCount(
                new LambdaQueryWrapper<FileMetadata>()
                        .eq(FileMetadata::getFileHash, fileHash)
        );
        
        if (referenceCount == 0) {
            // 没有其他引用，删除物理文件
            File physicalFile = new File(metadata.getStoragePath());
            if (physicalFile.exists()) {
                if (physicalFile.delete()) {
                    logger.info("物理文件删除成功: {}, 释放空间: {} bytes", 
                            metadata.getStoragePath(), metadata.getFileSize());
                } else {
                    logger.warn("物理文件删除失败: {}", metadata.getStoragePath());
                }
            } else {
                logger.warn("物理文件不存在: {}", metadata.getStoragePath());
            }
        } else {
            logger.info("物理文件仍有 {} 个引用，不删除物理文件: {}", 
                    referenceCount, metadata.getStoragePath());
        }
    }
    
    public FileMetadata getFileMetadata(String fileId) {
        FileMetadata metadata = fileMetadataMapper.selectOne(
                new LambdaQueryWrapper<FileMetadata>()
                        .eq(FileMetadata::getFileId, fileId)
        );
        
        if (metadata == null) {
            throw new RuntimeException("文件不存在");
        }
        
        return metadata;
    }
    
    // ==================== 分片上传相关方法 ====================
    
    /**
     * 检查文件和分片状态（支持秒传和断点续传）
     */
    public ChunkCheckResponse checkChunk(String fileMd5, Long userId) {
        ChunkCheckResponse response = new ChunkCheckResponse();
        
        // 1. 检查文件是否已存在（秒传）
        FileMetadata existingFile = fileMetadataMapper.selectOne(
                new LambdaQueryWrapper<FileMetadata>()
                        .eq(FileMetadata::getFileHash, fileMd5)
                        .last("LIMIT 1")
        );
        
        if (existingFile != null) {
            logger.info("文件已存在，支持秒传: {}", fileMd5);
            response.setFileExists(true);
            
            // 为当前用户创建元数据记录
            FileMetadata metadata = new FileMetadata();
            metadata.setFileId(UUID.randomUUID().toString().replace("-", ""));
            metadata.setFileName(existingFile.getFileName());
            metadata.setFileSize(existingFile.getFileSize());
            metadata.setFileType(existingFile.getFileType());
            metadata.setFileExt(existingFile.getFileExt());
            metadata.setFileHash(existingFile.getFileHash());
            metadata.setStoragePath(existingFile.getStoragePath());
            metadata.setUserId(userId);
            
            fileMetadataMapper.insert(metadata);
            response.setFileId(metadata.getFileId());
            response.setUploadedChunks(new ArrayList<>());
            return response;
        }
        
        // 2. 文件不存在，检查已上传的分片（断点续传）
        response.setFileExists(false);
        
        String chunkDir = uploadPath + File.separator + "chunks" + File.separator + fileMd5;
        File dir = new File(chunkDir);
        
        if (dir.exists() && dir.isDirectory()) {
            File[] chunkFiles = dir.listFiles((d, name) -> name.endsWith(".chunk"));
            if (chunkFiles != null && chunkFiles.length > 0) {
                List<Integer> uploadedChunks = Arrays.stream(chunkFiles)
                        .map(f -> f.getName().replace(".chunk", ""))
                        .map(Integer::parseInt)
                        .sorted()
                        .collect(Collectors.toList());
                response.setUploadedChunks(uploadedChunks);
                logger.info("检测到已上传的分片: {}, 数量: {}", fileMd5, uploadedChunks.size());
                return response;
            }
        }
        
        response.setUploadedChunks(new ArrayList<>());
        return response;
    }
    
    /**
     * 上传分片
     */
    public void uploadChunk(MultipartFile chunk, ChunkUploadRequest request) throws IOException {
        // 创建分片目录
        String chunkDir = uploadPath + File.separator + "chunks" + File.separator + request.getFileMd5();
        File dir = new File(chunkDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        // 保存分片
        String chunkFileName = request.getChunkNumber() + ".chunk";
        String chunkFilePath = chunkDir + File.separator + chunkFileName;
        
        Path path = Paths.get(chunkFilePath);
        Files.write(path, chunk.getBytes());
        
        logger.info("分片上传成功: {}, 分片序号: {}/{}", 
                request.getFileMd5(), request.getChunkNumber() + 1, request.getTotalChunks());
    }
    
    /**
     * 合并分片
     */
    public FileMetadata mergeChunks(ChunkMergeRequest request, Long userId) throws IOException {
        // 1. 检查用户存储容量
        checkStorageQuota(userId, request.getTotalSize());
        
        String fileMd5 = request.getFileMd5();
        String chunkDir = uploadPath + File.separator + "chunks" + File.separator + fileMd5;
        File dir = new File(chunkDir);
        
        if (!dir.exists()) {
            throw new RuntimeException("分片目录不存在");
        }
        
        // 1. 检查所有分片是否完整
        for (int i = 0; i < request.getTotalChunks(); i++) {
            File chunkFile = new File(chunkDir + File.separator + i + ".chunk");
            if (!chunkFile.exists()) {
                throw new RuntimeException("分片 " + i + " 不存在，无法合并");
            }
        }
        
        logger.info("开始合并分片: {}, 总分片数: {}", fileMd5, request.getTotalChunks());
        
        // 2. 创建最终文件
        String originalFilename = request.getFileName();
        String fileExt = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExt = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        String fileName = fileMd5 + fileExt;
        String finalFilePath = uploadPath + File.separator + fileName;
        
        // 3. 合并分片
        try (FileOutputStream fos = new FileOutputStream(finalFilePath);
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {
            
            for (int i = 0; i < request.getTotalChunks(); i++) {
                String chunkFilePath = chunkDir + File.separator + i + ".chunk";
                try (FileInputStream fis = new FileInputStream(chunkFilePath);
                     BufferedInputStream bis = new BufferedInputStream(fis)) {
                    
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = bis.read(buffer)) != -1) {
                        bos.write(buffer, 0, bytesRead);
                    }
                }
            }
            
            bos.flush();
        }
        
        logger.info("分片合并成功: {}", finalFilePath);
        
        // 4. 验证文件MD5
        File mergedFile = new File(finalFilePath);
        String calculatedMd5 = FileHashUtil.calculateMD5(mergedFile);
        if (!calculatedMd5.equalsIgnoreCase(fileMd5)) {
            // MD5不匹配，删除文件
            mergedFile.delete();
            throw new RuntimeException("文件MD5校验失败，文件可能已损坏");
        }
        
        logger.info("MD5校验通过: {}", fileMd5);
        
        // 5. 删除分片目录
        deleteChunkDirectory(dir);
        logger.info("分片目录清理完成: {}", chunkDir);
        
        // 6. 保存元数据
        FileMetadata metadata = new FileMetadata();
        metadata.setFileId(UUID.randomUUID().toString().replace("-", ""));
        metadata.setFileName(originalFilename);
        metadata.setFileSize(request.getTotalSize());
        metadata.setFileType(getContentType(fileExt));
        metadata.setFileExt(fileExt);
        metadata.setFileHash(fileMd5);
        metadata.setStoragePath(finalFilePath);
        metadata.setUserId(userId);
        
        fileMetadataMapper.insert(metadata);
        logger.info("大文件上传完成: {}, 文件ID: {}", originalFilename, metadata.getFileId());
        
        return metadata;
    }
    
    /**
     * 递归删除目录
     */
    private void deleteChunkDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteChunkDirectory(file);
                }
            }
        }
        dir.delete();
    }
    
    /**
     * 根据文件扩展名获取Content-Type
     */
    private String getContentType(String fileExt) {
        if (fileExt == null || fileExt.isEmpty()) {
            return "application/octet-stream";
        }
        
        switch (fileExt.toLowerCase()) {
            case ".jpg":
            case ".jpeg":
                return "image/jpeg";
            case ".png":
                return "image/png";
            case ".gif":
                return "image/gif";
            case ".pdf":
                return "application/pdf";
            case ".txt":
                return "text/plain";
            case ".doc":
                return "application/msword";
            case ".docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case ".xls":
                return "application/vnd.ms-excel";
            case ".xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case ".zip":
                return "application/zip";
            case ".mp4":
                return "video/mp4";
            case ".mp3":
                return "audio/mpeg";
            default:
                return "application/octet-stream";
        }
    }
    
    // ==================== 存储容量管理 ====================
    
    /**
     * 检查用户存储容量
     * 
     * @param userId 用户ID
     * @param fileSize 要上传的文件大小（字节）
     * @throws RuntimeException 如果容量不足
     */
    private void checkStorageQuota(Long userId, long fileSize) {
        // 1. 获取用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        Long storageQuota = user.getStorageQuota();
        if (storageQuota == null || storageQuota <= 0) {
            throw new RuntimeException("用户存储配额未设置");
        }
        
        // 2. 计算用户已用容量
        long usedStorage = getUserUsedStorage(userId);
        
        // 3. 检查是否超过配额
        if (usedStorage + fileSize > storageQuota) {
            long availableStorage = storageQuota - usedStorage;
            String message = String.format(
                "存储容量不足！已用: %.2f MB / %.2f MB, 可用: %.2f MB, 文件大小: %.2f MB",
                usedStorage / 1024.0 / 1024.0,
                storageQuota / 1024.0 / 1024.0,
                availableStorage / 1024.0 / 1024.0,
                fileSize / 1024.0 / 1024.0
            );
            logger.warn("用户 {} 存储容量不足: {}", userId, message);
            throw new RuntimeException(message);
        }
        
        logger.info("用户 {} 容量检查通过: 已用 {} / {}, 上传 {}", 
            userId, 
            formatSize(usedStorage), 
            formatSize(storageQuota), 
            formatSize(fileSize)
        );
    }
    
    /**
     * 获取用户已使用的存储容量
     * 
     * @param userId 用户ID
     * @return 已使用的字节数
     */
    public long getUserUsedStorage(Long userId) {
        // 查询用户所有文件的总大小
        List<FileMetadata> userFiles = fileMetadataMapper.selectList(
            new LambdaQueryWrapper<FileMetadata>()
                .eq(FileMetadata::getUserId, userId)
        );
        
        return userFiles.stream()
            .mapToLong(FileMetadata::getFileSize)
            .sum();
    }
    
    /**
     * 获取用户存储信息
     * 
     * @param userId 用户ID
     * @return 包含 usedStorage, storageQuota, availableStorage 的Map
     */
    public Map<String, Object> getUserStorageInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        long usedStorage = getUserUsedStorage(userId);
        long storageQuota = user.getStorageQuota() != null ? user.getStorageQuota() : 0;
        long availableStorage = storageQuota - usedStorage;
        
        Map<String, Object> info = new HashMap<>();
        info.put("usedStorage", usedStorage);
        info.put("storageQuota", storageQuota);
        info.put("availableStorage", Math.max(0, availableStorage));
        info.put("usagePercentage", storageQuota > 0 ? (double) usedStorage / storageQuota * 100 : 0);
        
        return info;
    }
    
    /**
     * 格式化文件大小
     */
    private String formatSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / 1024.0 / 1024.0);
        } else {
            return String.format("%.2f GB", size / 1024.0 / 1024.0 / 1024.0);
        }
    }
}
