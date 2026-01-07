package cn.edu.zjut.oss.userservice.controller;

import cn.edu.zjut.oss.userservice.dto.Result;
import cn.edu.zjut.oss.userservice.entity.User;
import cn.edu.zjut.oss.userservice.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户管理控制器
 * 
 * 提供管理员对用户的增删改查功能
 * 
 * @author OSS-View Team
 */
@RestController
@RequestMapping("/users")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * 获取用户列表（分页）
     * 
     * @param page 页码
     * @param pageSize 每页大小
     * @param keyword 搜索关键词
     * @param authentication 认证信息
     * @return 用户列表
     */
    @GetMapping
    public Result<Map<String, Object>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            Authentication authentication) {
        try {
            // 检查管理员权限
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(role)) {
                return Result.error("无权限访问");
            }
            
            Map<String, Object> result = userService.getUserList(page, pageSize, keyword);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取用户列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户详情
     * 
     * @param userId 用户ID
     * @param authentication 认证信息
     * @return 用户详情
     */
    @GetMapping("/{userId}")
    public Result<User> getUserById(@PathVariable Long userId, Authentication authentication) {
        try {
            // 检查管理员权限
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(role)) {
                return Result.error("无权限访问");
            }
            
            User user = userService.getUserById(userId);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("获取用户信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新用户状态
     * 
     * @param userId 用户ID
     * @param status 状态：0-禁用，1-启用
     * @param authentication 认证信息
     * @return 操作结果
     */
    @PutMapping("/{userId}/status")
    public Result<String> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam Integer status,
            Authentication authentication) {
        try {
            // 检查管理员权限
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(role)) {
                return Result.error("无权限操作");
            }
            
            userService.updateUserStatus(userId, status);
            return Result.success("用户状态更新成功");
        } catch (Exception e) {
            return Result.error("更新用户状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新用户角色
     * 
     * @param userId 用户ID
     * @param role 角色：user-普通用户，admin-管理员
     * @param authentication 认证信息
     * @return 操作结果
     */
    @PutMapping("/{userId}/role")
    public Result<String> updateUserRole(
            @PathVariable Long userId,
            @RequestParam String role,
            Authentication authentication) {
        try {
            // 检查管理员权限
            String authRole = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(authRole)) {
                return Result.error("无权限操作");
            }
            
            userService.updateUserRole(userId, role);
            return Result.success("用户角色更新成功");
        } catch (Exception e) {
            return Result.error("更新用户角色失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除用户
     * 
     * @param userId 用户ID
     * @param authentication 认证信息
     * @return 操作结果
     */
    @DeleteMapping("/{userId}")
    public Result<String> deleteUser(@PathVariable Long userId, Authentication authentication) {
        try {
            // 检查管理员权限
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(role)) {
                return Result.error("无权限操作");
            }
            
            // 获取当前登录用户ID
            Long currentUserId = Long.parseLong(authentication.getName().split(":")[1]);
            
            // 不能删除自己
            if (currentUserId.equals(userId)) {
                return Result.error("不能删除当前登录用户");
            }
            
            userService.deleteUser(userId);
            return Result.success("用户删除成功");
        } catch (Exception e) {
            return Result.error("删除用户失败: " + e.getMessage());
        }
    }
    
    /**
     * 重置用户密码
     * 
     * @param userId 用户ID
     * @param authentication 认证信息
     * @return 操作结果
     */
    @PostMapping("/{userId}/reset-password")
    public Result<String> resetPassword(@PathVariable Long userId, Authentication authentication) {
        try {
            // 检查管理员权限
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(role)) {
                return Result.error("无权限操作");
            }
            
            String newPassword = userService.resetPassword(userId);
            return Result.success(newPassword);
        } catch (Exception e) {
            return Result.error("重置密码失败: " + e.getMessage());
        }
    }
    
    /**
     * 修改用户存储配额
     * 
     * @param userId 用户ID
     * @param storageQuota 存储配额（字节）
     * @param authentication 认证信息
     * @return 操作结果
     */
    @PutMapping("/{userId}/storage-quota")
    public Result<String> updateStorageQuota(
            @PathVariable Long userId,
            @RequestParam Long storageQuota,
            Authentication authentication) {
        try {
            // 检查管理员权限
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(role)) {
                return Result.error("无权限操作");
            }
            
            if (storageQuota < 0) {
                return Result.error("存储配额不能为负数");
            }
            
            userService.updateStorageQuota(userId, storageQuota);
            return Result.success("存储配额修改成功");
        } catch (Exception e) {
            return Result.error("修改存储配额失败: " + e.getMessage());
        }
    }
}
