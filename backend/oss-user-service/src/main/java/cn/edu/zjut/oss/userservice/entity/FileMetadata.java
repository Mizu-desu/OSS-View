package cn.edu.zjut.oss.userservice.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 文件元数据实体类
 */
@Data
@TableName("file_metadata")
public class FileMetadata {
    /**
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 文件唯一ID
     */
    @TableField("file_id")
    private String fileId;
    
    /**
     * 文件名
     */
    @TableField("file_name")
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    @TableField("file_size")
    private Long fileSize;
    
    /**
     * 文件MIME类型
     */
    @TableField("file_type")
    private String fileType;
    
    /**
     * 文件扩展名
     */
    @TableField("file_ext")
    private String fileExt;
    
    /**
     * 文件MD5哈希值
     */
    @TableField("file_hash")
    private String fileHash;
    
    /**
     * 存储路径
     */
    @TableField("storage_path")
    private String storagePath;
    
    /**
     * 存储节点
     */
    @TableField("storage_node")
    private String storageNode;
    
    /**
     * 上传用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 逻辑删除标记：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted = 0;
    
    /**
     * 上传时间，自动填充
     */
    @TableField(value = "upload_time", fill = FieldFill.INSERT)
    private LocalDateTime uploadTime;
    
    /**
     * 更新时间，自动填充
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
