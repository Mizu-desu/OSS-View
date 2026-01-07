package cn.edu.zjut.oss.userservice.controller;

import cn.edu.zjut.oss.userservice.dto.LoginRequest;
import cn.edu.zjut.oss.userservice.dto.LoginResponse;
import cn.edu.zjut.oss.userservice.dto.RegisterRequest;
import cn.edu.zjut.oss.userservice.dto.Result;
import cn.edu.zjut.oss.userservice.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<LoginResponse> register(@RequestBody RegisterRequest request) {
        try {
            LoginResponse response = authService.register(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
    
    @GetMapping("/current")
    public Result<LoginResponse.UserInfo> getCurrentUser(Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            LoginResponse.UserInfo userInfo = authService.getCurrentUser(userId);
            return Result.success(userInfo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
