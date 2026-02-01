package com.yjxt.service;

import com.yjxt.dto.LoginDTO;
import com.yjxt.dto.RegisterDTO;
import com.yjxt.dto.LoginResultDTO;
import com.yjxt.dto.UserInfoDTO;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户登录
     */
    LoginResultDTO login(LoginDTO loginDTO);
    
    /**
     * 用户注册
     */
    void register(RegisterDTO registerDTO);
    
    /**
     * 获取当前用户信息
     */
    UserInfoDTO getUserInfo();
    
    /**
     * 登出
     */
    void logout();
    
    /**
     * 修改密码
     */
    void changePassword(String oldPassword, String newPassword);
    
    /**
     * 更新用户资料
     */
    void updateProfile(java.util.Map<String, Object> params);
}
