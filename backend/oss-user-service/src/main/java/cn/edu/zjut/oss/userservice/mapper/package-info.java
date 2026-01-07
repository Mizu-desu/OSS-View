/**
 * 数据访问层（Mapper）包
 * 
 * <p>使用 MyBatis-Plus 提供的 BaseMapper 接口，提供基础的 CRUD 操作：
 * <ul>
 *   <li>insert - 插入记录</li>
 *   <li>selectById - 根据ID查询</li>
 *   <li>selectList - 条件查询列表</li>
 *   <li>selectPage - 分页查询</li>
 *   <li>updateById - 根据ID更新</li>
 *   <li>deleteById - 根据ID删除（支持逻辑删除）</li>
 * </ul>
 * 
 * <p>主要 Mapper：
 * <ul>
 *   <li>{@link cn.edu.zjut.oss.userservice.mapper.UserMapper} - 用户数据访问</li>
 *   <li>{@link cn.edu.zjut.oss.userservice.mapper.FileMetadataMapper} - 文件元数据访问</li>
 * </ul>
 * 
 * @author OSS-View Team
 * @since 1.0.0
 */
package cn.edu.zjut.oss.userservice.mapper;
