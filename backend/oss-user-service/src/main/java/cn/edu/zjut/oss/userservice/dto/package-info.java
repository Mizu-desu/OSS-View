/**
 * 数据传输对象（Data Transfer Object）包
 * 
 * <p>包含用于前后端数据交互的所有DTO类：
 * <ul>
 *   <li>请求DTO：接收客户端请求数据</li>
 *   <li>响应DTO：返回给客户端的数据</li>
 *   <li>通用结果封装类</li>
 * </ul>
 * 
 * <p>主要类：
 * <ul>
 *   <li>{@link cn.edu.zjut.oss.userservice.dto.Result} - 统一响应结果封装</li>
 *   <li>{@link cn.edu.zjut.oss.userservice.dto.LoginRequest} - 登录请求</li>
 *   <li>{@link cn.edu.zjut.oss.userservice.dto.LoginResponse} - 登录响应</li>
 *   <li>{@link cn.edu.zjut.oss.userservice.dto.RegisterRequest} - 注册请求</li>
 *   <li>{@link cn.edu.zjut.oss.userservice.dto.ChunkUploadRequest} - 分片上传请求</li>
 *   <li>{@link cn.edu.zjut.oss.userservice.dto.ChunkMergeRequest} - 分片合并请求</li>
 *   <li>{@link cn.edu.zjut.oss.userservice.dto.ChunkCheckResponse} - 分片检查响应</li>
 * </ul>
 * 
 * @author OSS-View Team
 * @since 1.0.0
 */
package cn.edu.zjut.oss.userservice.dto;
