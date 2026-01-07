/**
 * 控制器层（Controller）包
 * 
 * <p>提供 RESTful API 接口：
 * <ul>
 *   <li>用户认证接口（登录、注册、获取用户信息）</li>
 *   <li>文件管理接口（上传、下载、删除、查询）</li>
 *   <li>分片上传接口（检查、上传、合并）</li>
 *   <li>文件统计接口（去重统计、存储统计）</li>
 * </ul>
 * 
 * <p>主要控制器：
 * <ul>
 *   <li>{@link cn.edu.zjut.oss.userservice.controller.AuthController} - 认证控制器</li>
 *   <li>{@link cn.edu.zjut.oss.userservice.controller.FileController} - 文件管理控制器</li>
 *   <li>{@link cn.edu.zjut.oss.userservice.controller.FileStatisticsController} - 文件统计控制器</li>
 * </ul>
 * 
 * @author OSS-View Team
 * @since 1.0.0
 */
package cn.edu.zjut.oss.userservice.controller;
