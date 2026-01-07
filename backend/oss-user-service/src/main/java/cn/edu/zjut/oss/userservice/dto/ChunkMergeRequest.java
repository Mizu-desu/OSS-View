package cn.edu.zjut.oss.userservice.dto;

import lombok.Data;

/**
 * 分片合并请求
 */
@Data
public class ChunkMergeRequest {
    
    /**
     * 文件MD5（唯一标识）
     */
    private String fileMd5;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 总分片数
     */
    private Integer totalChunks;
    
    /**
     * 文件总大小
     */
    private Long totalSize;
}
