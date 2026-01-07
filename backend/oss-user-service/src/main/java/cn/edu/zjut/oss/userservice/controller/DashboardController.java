package cn.edu.zjut.oss.userservice.controller;

import cn.edu.zjut.oss.userservice.dto.Result;
import cn.edu.zjut.oss.userservice.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 仪表盘控制器
 * 
 * 提供管理员仪表盘数据统计接口
 * 
 * @author OSS-View Team
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }
    
    /**
     * 获取系统统计信息
     * 
     * @param authentication 认证信息
     * @return 统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getSystemStats(Authentication authentication) {
        try {
            // 检查管理员权限
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(role)) {
                return Result.error("无权限访问");
            }
            
            Map<String, Object> stats = dashboardService.getSystemStats();
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户增长趋势（最近7天）
     * 
     * @param authentication 认证信息
     * @return 用户增长数据
     */
    @GetMapping("/user-growth")
    public Result<Map<String, Object>> getUserGrowth(Authentication authentication) {
        try {
            // 检查管理员权限
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(role)) {
                return Result.error("无权限访问");
            }
            
            Map<String, Object> growth = dashboardService.getUserGrowthTrend();
            return Result.success(growth);
        } catch (Exception e) {
            return Result.error("获取用户增长趋势失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取存储使用情况
     * 
     * @param authentication 认证信息
     * @return 存储统计数据
     */
    @GetMapping("/storage")
    public Result<Map<String, Object>> getStorageStats(Authentication authentication) {
        try {
            // 检查管理员权限
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(role)) {
                return Result.error("无权限访问");
            }
            
            Map<String, Object> storage = dashboardService.getStorageStats();
            return Result.success(storage);
        } catch (Exception e) {
            return Result.error("获取存储统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取文件类型分布
     * 
     * @param authentication 认证信息
     * @return 文件类型统计
     */
    @GetMapping("/file-types")
    public Result<Map<String, Object>> getFileTypeDistribution(Authentication authentication) {
        try {
            // 检查管理员权限
            String role = authentication.getAuthorities().iterator().next().getAuthority();
            if (!"ROLE_ADMIN".equals(role)) {
                return Result.error("无权限访问");
            }
            
            Map<String, Object> fileTypes = dashboardService.getFileTypeDistribution();
            return Result.success(fileTypes);
        } catch (Exception e) {
            return Result.error("获取文件类型分布失败: " + e.getMessage());
        }
    }
}
