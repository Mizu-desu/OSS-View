package cn.edu.zjut.oss.userservice.controller;

import cn.edu.zjut.oss.userservice.dto.ChunkCheckResponse;
import cn.edu.zjut.oss.userservice.dto.ChunkMergeRequest;
import cn.edu.zjut.oss.userservice.dto.ChunkUploadRequest;
import cn.edu.zjut.oss.userservice.dto.Result;
import cn.edu.zjut.oss.userservice.entity.FileMetadata;
import cn.edu.zjut.oss.userservice.service.FileService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.RandomAccessFile;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 文件管理控制器
 * 
 * 提供文件的增删改查、上传下载、分片上传等核心功能
 * 支持大文件分片上传、断点续传、秒传、文件预览等特性
 * 
 * @author OSS-View Team
 */
@RestController
@RequestMapping("/files")
public class FileController {
    
    private final FileService fileService;
    
    /**
     * 构造函数 - 依赖注入
     */
    public FileController(FileService fileService) {
        this.fileService = fileService;
    }
    
    /**
     * 获取文件列表（分页查询）
     * 
     * @param page 页码，默认第1页
     * @param pageSize 每页大小，默认10条
     * @param keyword 搜索关键词（可选），支持文件名模糊查询
     * @param authentication 认证信息，自动注入当前登录用户
     * @return 包含文件列表、总数、分页信息的结果对象
     */
    @GetMapping
    public Result<Map<String, Object>> getFileList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long userId,
            Authentication authentication) {
        try {
            // 从认证信息中获取当前登录用户ID
            Long currentUserId = (Long) authentication.getPrincipal();
            
            // 检查是否为管理员
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            boolean isAdmin = "ROLE_ADMIN".equals(role);
            
            // 如果是管理员且没有指定 userId，返回所有文件
            // 如果是普通用户或指定了 userId，返回对应用户的文件
            Long targetUserId = (isAdmin && userId == null) ? null : (userId != null ? userId : currentUserId);
            
            // 调用服务层获取文件列表
            Map<String, Object> result = fileService.getFileList(targetUserId, page, pageSize, keyword);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 上传文件（传统方式）
     * 
     * 适用于小文件（<10MB）直接上传
     * 支持文件去重：相同MD5的文件会复用存储，节省空间
     * 
     * @param file 上传的文件
     * @param authentication 认证信息
     * @return 文件元数据信息
     */
    @PostMapping("/upload")
    public Result<FileMetadata> uploadFile(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            // 调用服务层上传文件，自动处理文件去重
            FileMetadata metadata = fileService.uploadFile(file, userId);
            return Result.success(metadata);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 下载文件
     * 
     * 支持两种下载模式：
     * 1. 完整下载：返回整个文件
     * 2. 断点续传：通过Range请求头支持分段下载，适用于大文件或网络不稳定场景
     * 
     * @param fileId 文件ID
     * @param range Range请求头，格式："bytes=start-end"，用于断点续传
     * @return 文件资源
     */
    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable String fileId,
            @RequestHeader(value = "Range", required = false) String range) {
        try {
            // 获取文件元数据
            FileMetadata metadata = fileService.getFileMetadata(fileId);
            File file = new File(metadata.getStoragePath());
            
            // 检查文件是否存在
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }
            
            long fileSize = file.length();
            // URL编码文件名，防止中文乱码
            String encodedFileName = URLEncoder.encode(metadata.getFileName(), "UTF-8");
            
            // 场景1：没有Range请求头，返回完整文件
            if (range == null || range.isEmpty()) {
                Resource resource = new FileSystemResource(file);
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .contentLength(fileSize)
                        .header(HttpHeaders.CONTENT_DISPOSITION, 
                                "attachment; filename=\"" + encodedFileName + "\"")
                        .header(HttpHeaders.ACCEPT_RANGES, "bytes")  // 告知客户端支持Range请求
                        .body(resource);
            }
            
            // 场景2：处理Range请求（断点续传）
            long start = 0;
            long end = fileSize - 1;
            
            // 解析Range请求头，格式："bytes=100-200" 或 "bytes=100-"
            if (range.startsWith("bytes=")) {
                String[] ranges = range.substring(6).split("-");
                start = Long.parseLong(ranges[0]);
                if (ranges.length > 1 && !ranges[1].isEmpty()) {
                    end = Long.parseLong(ranges[1]);
                }
            }
            
            long contentLength = end - start + 1;
            
            // 使用RandomAccessFile读取文件的指定范围
            RandomAccessFile randomAccessFile = new RandomAccessFile(file, "r");
            randomAccessFile.seek(start);  // 移动到起始位置
            
            byte[] buffer = new byte[(int) contentLength];
            randomAccessFile.read(buffer);
            randomAccessFile.close();
            
            ByteArrayResource resource = new ByteArrayResource(buffer);
            
            // 返回206 Partial Content状态码和Content-Range响应头
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(contentLength)
                    .header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileSize)
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + encodedFileName + "\"")
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 删除文件
     * 
     * 智能删除策略：
     * - 标记元数据为已删除
     * - 检查文件引用计数，只有当没有其他用户引用时才删除物理文件
     * - 实现文件去重的安全删除机制
     * 
     * @param fileId 文件ID
     * @param authentication 认证信息，用于权限校验
     * @return 删除结果
     */
    @DeleteMapping("/{fileId}")
    public Result<Void> deleteFile(
            @PathVariable String fileId,
            Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            // 调用服务层删除，会自动处理引用计数
            fileService.deleteFile(fileId, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取文件详情
     * 
     * 返回文件的完整元数据信息，包括：
     * - 文件名、大小、类型、扩展名
     * - MD5哈希值、存储路径
     * - 上传时间、用户ID等
     * 
     * @param fileId 文件ID
     * @return 文件元数据
     */
    @GetMapping("/{fileId}")
    public Result<FileMetadata> getFileDetail(@PathVariable String fileId) {
        try {
            FileMetadata metadata = fileService.getFileMetadata(fileId);
            return Result.success(metadata);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 预览文件
     * 
     * 用于在线预览文件内容，支持：
     * - 图片（jpg、png、gif等）
     * - 视频（mp4等）
     * - 音频（mp3等）
     * - PDF文档
     * - 文本文件等
     * 
     * 特点：
     * - Content-Disposition设为inline，浏览器会尝试直接显示而非下载
     * - 支持通过URL参数传递token，兼容<img>/<video>等HTML标签
     * - 设置缓存策略，提升重复访问性能
     * 
     * @param fileId 文件ID
     * @param token 认证令牌（可选），用于HTML标签访问
     * @param authentication 认证信息
     * @return 文件资源，设置为inline模式
     */
    @GetMapping("/{fileId}/preview")
    public ResponseEntity<Resource> previewFile(
            @PathVariable String fileId,
            @RequestParam(required = false) String token,
            Authentication authentication) {
        try {
            // 支持通过URL参数传递token，用于<img>/<video>/<audio>/<iframe>等标签
            // 因为这些HTML标签无法设置Authorization请求头
            // 如果token存在但authentication为null，这是正常的，因为JWT过滤器只处理Header
            // TODO: 这里可以添加token验证逻辑，增强安全性
            
            FileMetadata metadata = fileService.getFileMetadata(fileId);
            File file = new File(metadata.getStoragePath());
            
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(file);
            
            // 根据文件元数据设置正确的Content-Type
            // 这样浏览器才知道如何正确显示文件
            String contentType = metadata.getFileType();
            if (contentType == null || contentType.isEmpty()) {
                contentType = "application/octet-stream";
            }
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")  // inline模式：浏览器尝试显示
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")  // 缓存1小时，提升性能
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // ==================== 分片上传接口 ====================
    // 用于大文件（>10MB）的分片上传，支持秒传、断点续传等高级特性
    
    /**
     * 检查文件和分片状态（秒传、断点续传）
     * 
     * 上传前的预检接口，实现两个核心功能：
     * 
     * 1. 秒传检测：
     *    - 根据文件MD5检查服务器是否已存在相同文件
     *    - 如果存在，直接为当前用户创建元数据记录，无需上传
     *    - 极大节省上传时间和带宽
     * 
     * 2. 断点续传：
     *    - 返回已上传的分片列表
     *    - 前端可以跳过已上传的分片，只上传缺失部分
     *    - 提升大文件上传的容错性
     * 
     * @param fileMd5 文件的MD5哈希值，用于唯一标识文件内容
     * @param authentication 认证信息
     * @return 检查结果，包含fileExists、uploadedChunks、fileId
     */
    @GetMapping("/chunk/check")
    public Result<ChunkCheckResponse> checkChunk(
            @RequestParam String fileMd5,
            Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            ChunkCheckResponse response = fileService.checkChunk(fileMd5, userId);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 上传分片
     * 
     * 接收并保存文件的单个分片，核心流程：
     * 1. 根据文件MD5创建临时分片目录
     * 2. 将分片保存为 {chunkNumber}.chunk 文件
     * 3. 等待所有分片上传完成后再合并
     * 
     * 分片策略：
     * - 默认每片5MB
     * - 支持并发上传多个分片
     * - 每个分片独立，失败不影响其他分片
     * 
     * @param chunk 分片文件
     * @param fileMd5 文件MD5，用于分组管理分片
     * @param fileName 原始文件名
     * @param chunkNumber 分片序号（从0开始）
     * @param chunkSize 当前分片大小
     * @param totalChunks 总分片数
     * @param totalSize 文件总大小
     * @param authentication 认证信息
     * @return 上传结果
     */
    @PostMapping("/chunk/upload")
    public Result<Void> uploadChunk(
            @RequestParam("chunk") MultipartFile chunk,
            @RequestParam String fileMd5,
            @RequestParam String fileName,
            @RequestParam Integer chunkNumber,
            @RequestParam Long chunkSize,
            @RequestParam Integer totalChunks,
            @RequestParam Long totalSize,
            Authentication authentication) {
        try {
            // 封装分片上传请求参数
            ChunkUploadRequest request = new ChunkUploadRequest();
            request.setFileMd5(fileMd5);
            request.setFileName(fileName);
            request.setChunkNumber(chunkNumber);
            request.setChunkSize(chunkSize);
            request.setTotalChunks(totalChunks);
            request.setTotalSize(totalSize);
            
            // 保存分片到临时目录
            fileService.uploadChunk(chunk, request);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 合并分片
     * 
     * 所有分片上传完成后，合并为完整文件，核心流程：
     * 
     * 1. 完整性校验：
     *    - 检查所有分片是否都已上传
     *    - 缺失任何分片都会抛出异常
     * 
     * 2. 分片合并：
     *    - 按序号顺序读取所有分片
     *    - 写入到最终文件中
     *    - 使用流式处理，内存占用小
     * 
     * 3. MD5校验：
     *    - 计算合并后文件的MD5
     *    - 与客户端提供的MD5比对
     *    - 不一致则删除文件并报错，确保文件完整性
     * 
     * 4. 清理临时文件：
     *    - 删除所有分片文件
     *    - 删除临时分片目录
     *    - 释放磁盘空间
     * 
     * 5. 保存元数据：
     *    - 创建文件元数据记录
     *    - 关联到当前用户
     *    - 返回文件信息
     * 
     * @param request 合并请求，包含fileMd5、fileName、totalChunks、totalSize
     * @param authentication 认证信息
     * @return 合并后的文件元数据
     */
    @PostMapping("/chunk/merge")
    public Result<FileMetadata> mergeChunks(
            @RequestBody ChunkMergeRequest request,
            Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            // 执行分片合并，返回最终文件信息
            FileMetadata metadata = fileService.mergeChunks(request, userId);
            return Result.success(metadata);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取用户存储信息
     * 
     * @param authentication 认证信息
     * @return 存储信息：usedStorage、storageQuota、availableStorage、usagePercentage
     */
    @GetMapping("/storage-info")
    public Result<Map<String, Object>> getStorageInfo(Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            Map<String, Object> info = fileService.getUserStorageInfo(userId);
            return Result.success(info);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
