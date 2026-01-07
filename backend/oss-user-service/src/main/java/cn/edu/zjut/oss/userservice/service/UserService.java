package cn.edu.zjut.oss.userservice.service;

import cn.edu.zjut.oss.userservice.entity.User;
import cn.edu.zjut.oss.userservice.mapper.UserMapper;
import cn.edu.zjut.oss.userservice.utils.PasswordGenerator;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务类
 * 
 * 提供用户管理相关业务逻辑
 * 
 * @author OSS-View Team
 */
@Service
public class UserService {
    
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    
    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }
    
    /**
     * 获取用户列表（分页）
     * 
     * @param page 页码
     * @param pageSize 每页大小
     * @param keyword 搜索关键词
     * @return 用户列表
     */
    public Map<String, Object> getUserList(Integer page, Integer pageSize, String keyword) {
        Page<User> pageParam = new Page<>(page, pageSize);
        
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索：用户名或邮箱
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                    .like(User::getUsername, keyword)
                    .or()
                    .like(User::getEmail, keyword)
            );
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(User::getCreateTime);
        
        Page<User> userPage = userMapper.selectPage(pageParam, queryWrapper);
        
        // 隐藏密码信息
        userPage.getRecords().forEach(user -> user.setPassword(null));
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", userPage.getRecords());
        result.put("total", userPage.getTotal());
        result.put("page", userPage.getCurrent());
        result.put("pageSize", userPage.getSize());
        
        return result;
    }
    
    /**
     * 根据ID获取用户
     * 
     * @param userId 用户ID
     * @return 用户信息
     */
    public User getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 隐藏密码
        user.setPassword(null);
        return user;
    }
    
    /**
     * 更新用户状态
     * 
     * @param userId 用户ID
     * @param status 状态：0-禁用，1-启用
     */
    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
    }
    
    /**
     * 更新用户角色
     * 
     * @param userId 用户ID
     * @param role 角色：user-普通用户，admin-管理员
     */
    public void updateUserRole(Long userId, String role) {
        if (!"user".equals(role) && !"admin".equals(role)) {
            throw new RuntimeException("无效的角色");
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setRole(role);
        userMapper.updateById(user);
    }
    
    /**
     * 删除用户
     * 
     * @param userId 用户ID
     */
    public void deleteUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 删除用户
        userMapper.deleteById(userId);
        
        // TODO: 可以在这里添加级联删除用户的文件等资源的逻辑
    }
    
    /**
     * 重置用户密码
     * 
     * @param userId 用户ID
     * @return 新密码（明文）
     */
    public String resetPassword(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 生成随机密码
        String newPassword = PasswordGenerator.generatePassword();
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        
        // 返回明文密码供管理员告知用户
        return newPassword;
    }
    
    /**
     * 修改用户存储配额
     * 
     * @param userId 用户ID
     * @param storageQuota 存储配额（字节）
     */
    public void updateStorageQuota(Long userId, Long storageQuota) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setStorageQuota(storageQuota);
        userMapper.updateById(user);
    }
}
