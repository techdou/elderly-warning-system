package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yjxt.dto.LoginDTO;
import com.yjxt.dto.RegisterDTO;
import com.yjxt.dto.LoginResultDTO;
import com.yjxt.dto.UserInfoDTO;
import com.yjxt.entity.SysUser;
import com.yjxt.entity.GridWorker;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.entity.GridCommunity;
import com.yjxt.mapper.SysUserMapper;
import com.yjxt.mapper.GridWorkerMapper;
import com.yjxt.mapper.ElderlyInfoMapper;
import com.yjxt.mapper.GridCommunityMapper;
import com.yjxt.security.JwtUtils;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final SysUserMapper userMapper;
    private final GridWorkerMapper gridWorkerMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final GridCommunityMapper gridCommunityMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    
    @Override
    public LoginResultDTO login(LoginDTO loginDTO) {
        // 根据用户名查询用户
        SysUser user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证密码（同时支持BCrypt加密和明文密码，便于测试）
        boolean passwordMatch = false;
        try {
            passwordMatch = passwordEncoder.matches(loginDTO.getPassword(), user.getPassword());
        } catch (Exception e) {
            // BCrypt匹配失败，尝试明文匹配
        }
        if (!passwordMatch) {
            // 尝试明文密码匹配
            passwordMatch = loginDTO.getPassword().equals(user.getPassword());
        }
        if (!passwordMatch) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证角色
        if (!user.getRoleCode().equals(loginDTO.getRole())) {
            throw new RuntimeException("该账号没有此角色权限");
        }
        
        // 验证状态
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }
        
        // 生成 Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRoleCode());
        
        // 更新最后登录时间（不影响登录结果）
        try {
            SysUser updateUser = new SysUser();
            updateUser.setId(user.getId());
            updateUser.setLastLoginTime(java.time.LocalDateTime.now());
            userMapper.updateById(updateUser);
        } catch (Exception e) {
            // 更新登录时间失败不影响登录
            System.err.println("更新登录时间失败: " + e.getMessage());
        }
        
        return new LoginResultDTO(token, user.getRoleCode());
    }
    
    @Override
    @Transactional
    public void register(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        SysUser existUser = userMapper.selectByUsername(registerDTO.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查手机号是否已存在
        existUser = userMapper.selectByPhone(registerDTO.getPhone());
        if (existUser != null) {
            throw new RuntimeException("手机号已被注册");
        }
        
        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setPhone(registerDTO.getPhone());
        user.setIdCard(registerDTO.getIdCard());
        user.setRoleCode(registerDTO.getRole());
        user.setStatus(1);
        
        userMapper.insert(user);
    }
    
    @Override
    public UserInfoDTO getUserInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        UserInfoDTO userInfo = new UserInfoDTO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());
        userInfo.setPhone(user.getPhone());
        userInfo.setAvatar(user.getAvatar());
        userInfo.setRole(user.getRoleCode());
        
        // 如果是随访人员，查询额外信息
        if ("followup".equals(user.getRoleCode())) {
            LambdaQueryWrapper<GridWorker> gwWrapper = new LambdaQueryWrapper<>();
            gwWrapper.eq(GridWorker::getUserId, userId)
                     .eq(GridWorker::getDeleted, 0)
                     .last("LIMIT 1");
            GridWorker worker = gridWorkerMapper.selectOne(gwWrapper);
            
            if (worker != null) {
                // 获取网格名称
                if (worker.getCommunityId() != null) {
                    GridCommunity community = gridCommunityMapper.selectById(worker.getCommunityId());
                    if (community != null) {
                        userInfo.setGridName(community.getName());
                    }
                }
                
                // 获取管辖老人数量
                LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
                elderlyWrapper.eq(ElderlyInfo::getGridWorkerId, worker.getId())
                              .eq(ElderlyInfo::getDeleted, 0);
                Long elderlyCount = elderlyInfoMapper.selectCount(elderlyWrapper);
                userInfo.setElderlyCount(elderlyCount.intValue());
                
                // 获取入职时间
                if (worker.getEntryDate() != null) {
                    userInfo.setJoinDate(worker.getEntryDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                }
            }
        }
        
        return userInfo;
    }
    
    @Override
    public void logout() {
        // JWT 是无状态的，登出只需要前端清除 Token
        // 如果需要服务端管理，可以将 Token 加入黑名单（使用 Redis）
    }
    
    @Override
    public void changePassword(String oldPassword, String newPassword) {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = userMapper.selectById(userId);
        
        // 验证原密码（同时支持BCrypt加密和明文密码）
        boolean oldPasswordMatch = false;
        try {
            oldPasswordMatch = passwordEncoder.matches(oldPassword, user.getPassword());
        } catch (Exception e) {
            // BCrypt匹配失败
        }
        if (!oldPasswordMatch) {
            oldPasswordMatch = oldPassword.equals(user.getPassword());
        }
        if (!oldPasswordMatch) {
            throw new RuntimeException("原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }
    
    @Override
    public void updateProfile(java.util.Map<String, Object> params) {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = userMapper.selectById(userId);
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (params.get("realName") != null) {
            user.setRealName((String) params.get("realName"));
        }
        if (params.get("phone") != null) {
            user.setPhone((String) params.get("phone"));
        }
        if (params.get("email") != null) {
            user.setEmail((String) params.get("email"));
        }
        if (params.get("gender") != null) {
            user.setGender((Integer) params.get("gender"));
        }
        
        userMapper.updateById(user);
    }
}
