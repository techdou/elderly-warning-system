package com.yjxt.controller;

import com.yjxt.common.Result;
import com.yjxt.dto.LoginDTO;
import com.yjxt.dto.RegisterDTO;
import com.yjxt.dto.LoginResultDTO;
import com.yjxt.dto.UserInfoDTO;
import com.yjxt.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResultDTO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginResultDTO result = authService.login(loginDTO);
        return Result.success("登录成功", result);
    }
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        authService.register(registerDTO);
        return Result.success("注册成功", null);
    }
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo() {
        UserInfoDTO userInfo = authService.getUserInfo();
        return Result.success(Map.of(
            "userInfo", userInfo,
            "permissions", userInfo.getPermissions() != null ? userInfo.getPermissions() : java.util.List.of(),
            "menus", userInfo.getMenus() != null ? userInfo.getMenus() : java.util.List.of()
        ));
    }
    
    /**
     * 登出
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success("登出成功", null);
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        authService.changePassword(oldPassword, newPassword);
        return Result.success("密码修改成功", null);
    }
    
    /**
     * 更新用户资料
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, Object> params) {
        authService.updateProfile(params);
        return Result.success("资料更新成功", null);
    }
}
