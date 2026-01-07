package cn.edu.zjut.oss.userservice.mapper;

import cn.edu.zjut.oss.userservice.entity.FileMetadata;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件元数据 Mapper 接口
 * 
 * 继承 MyBatis-Plus 的 BaseMapper，提供基础的 CRUD 操作
 * 自定义查询方法使用 QueryWrapper 或 LambdaQueryWrapper 实现
 */
@Mapper
public interface FileMetadataMapper extends BaseMapper<FileMetadata> {
    // BaseMapper 已提供以下基础方法：
    // - insert(T entity): 插入一条记录
    // - deleteById(Serializable id): 根据ID删除（支持逻辑删除）
    // - updateById(T entity): 根据ID更新
    // - selectById(Serializable id): 根据ID查询
    // - selectList(Wrapper<T> queryWrapper): 条件查询列表
    // - selectOne(Wrapper<T> queryWrapper): 条件查询单条
    // - selectCount(Wrapper<T> queryWrapper): 条件查询总数
    // - selectPage(Page<T> page, Wrapper<T> queryWrapper): 分页查询
    
    // 原 JPA 方法迁移说明：
    // 1. findByUserIdAndIsDeleted(userId, 0, pageable)
    //    改为: selectPage(page, new LambdaQueryWrapper<FileMetadata>()
    //                      .eq(FileMetadata::getUserId, userId))
    //    注意：isDeleted 由 @TableLogic 自动处理
    //
    // 2. findByFileIdAndIsDeleted(fileId, 0)
    //    改为: selectOne(new LambdaQueryWrapper<FileMetadata>()
    //                    .eq(FileMetadata::getFileId, fileId))
    //
    // 3. findByUserIdAndFileNameContainingAndIsDeleted(userId, fileName, 0, pageable)
    //    改为: selectPage(page, new LambdaQueryWrapper<FileMetadata>()
    //                      .eq(FileMetadata::getUserId, userId)
    //                      .like(FileMetadata::getFileName, fileName))
    //
    // 4. findFirstByFileHashAndIsDeleted(fileHash, 0)
    //    改为: selectOne(new LambdaQueryWrapper<FileMetadata>()
    //                    .eq(FileMetadata::getFileHash, fileHash)
    //                    .last("LIMIT 1"))
    //
    // 5. countByFileHashAndIsDeleted(fileHash, 0)
    //    改为: selectCount(new LambdaQueryWrapper<FileMetadata>()
    //                      .eq(FileMetadata::getFileHash, fileHash))
}
