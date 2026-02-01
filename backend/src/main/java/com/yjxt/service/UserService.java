package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.SysUser;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 获取用户分页列表
     */
    Page<SysUser> getUserPage(Page<SysUser> page, String username, String realName, String roleCode, Integer status);
    
    /**
     * 获取用户详情
     */
    SysUser getUserById(Long id);
    
    /**
     * 根据用户名获取用户
     */
    SysUser getUserByUsername(String username);
    
    /**
     * 新增用户
     */
    void addUser(SysUser user);
    
    /**
     * 修改用户
     */
    void updateUser(SysUser user);
    
    /**
     * 删除用户
     */
    void deleteUser(Long id);
    
    /**
     * 修改用户状态
     */
    void updateUserStatus(Long id, Integer status);
    
    /**
     * 重置密码
     */
    void resetPassword(Long id, String newPassword);
}
