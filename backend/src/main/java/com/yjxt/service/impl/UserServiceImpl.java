package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.SysUser;
import com.yjxt.mapper.SysUserMapper;
import com.yjxt.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public Page<SysUser> getUserPage(Page<SysUser> page, String username, String realName, String roleCode, Integer status) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), SysUser::getUsername, username)
               .like(StringUtils.hasText(realName), SysUser::getRealName, realName)
               .eq(StringUtils.hasText(roleCode), SysUser::getRoleCode, roleCode)
               .eq(status != null, SysUser::getStatus, status)
               .orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = userMapper.selectPage(page, wrapper);
        // 清除密码字段
        result.getRecords().forEach(user -> user.setPassword(null));
        return result;
    }
    
    @Override
    public SysUser getUserById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
    
    @Override
    public SysUser getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
    
    @Override
    public void addUser(SysUser user) {
        // 检查用户名是否存在
        SysUser existing = userMapper.selectByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 加密密码
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            // 默认密码
            user.setPassword(passwordEncoder.encode("123456"));
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        userMapper.insert(user);
    }
    
    @Override
    public void updateUser(SysUser user) {
        // 不更新密码
        user.setPassword(null);
        userMapper.updateById(user);
    }
    
    @Override
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }
    
    @Override
    public void updateUserStatus(Long id, Integer status) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }
    
    @Override
    public void resetPassword(Long id, String newPassword) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        String password = newPassword != null ? newPassword : "123456";
        user.setPassword(passwordEncoder.encode(password));
        userMapper.updateById(user);
    }
}
