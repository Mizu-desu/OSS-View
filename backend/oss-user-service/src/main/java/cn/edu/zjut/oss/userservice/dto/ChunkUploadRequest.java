package cn.edu.zjut.oss.userservice.dto;

import lombok.Data;

/**
 * 分片上传请求
 */
@Data
public class ChunkUploadRequest {
    
    /**
     * 文件MD5（唯一标识）
     */
    private String fileMd5;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 分片序号（从0开始）
     */
    private Integer chunkNumber;
    
    /**
     * 分片大小
     */
    private Long chunkSize;
    
    /**
     * 总分片数
     */
    private Integer totalChunks;
    
    /**
     * 文件总大小
     */
    private Long totalSize;
}
