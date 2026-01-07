package cn.edu.zjut.oss.userservice.dto;

import lombok.Data;
import java.util.List;

/**
 * 分片检查响应
 */
@Data
public class ChunkCheckResponse {
    
    /**
     * 文件是否已存在（秒传）
     */
    private Boolean fileExists;
    
    /**
     * 已上传的分片列表（断点续传）
     */
    private List<Integer> uploadedChunks;
    
    /**
     * 文件ID（如果文件已存在）
     */
    private String fileId;
}
