package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.SysPermission;
import com.yjxt.entity.SysRole;
import com.yjxt.entity.SysRolePermission;
import com.yjxt.mapper.SysPermissionMapper;
import com.yjxt.mapper.SysRoleMapper;
import com.yjxt.mapper.SysRolePermissionMapper;
import com.yjxt.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色服务实现
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    
    @Override
    public Page<SysRole> getRolePage(Page<SysRole> page, String roleName, Integer status) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(roleName != null, SysRole::getRoleName, roleName)
               .eq(status != null, SysRole::getStatus, status)
               .orderByAsc(SysRole::getSortOrder);
        return roleMapper.selectPage(page, wrapper);
    }
    
    @Override
    public List<SysRole> getAllRoles() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getStatus, 1)
               .orderByAsc(SysRole::getSortOrder);
        return roleMapper.selectList(wrapper);
    }
    
    @Override
    public SysRole getRoleById(Long id) {
        return roleMapper.selectById(id);
    }
    
    @Override
    public SysRole getRoleByCode(String roleCode) {
        return roleMapper.selectByRoleCode(roleCode);
    }
    
    @Override
    public void addRole(SysRole role) {
        // 检查角色编码是否存在
        SysRole existing = roleMapper.selectByRoleCode(role.getRoleCode());
        if (existing != null) {
            throw new RuntimeException("角色编码已存在");
        }
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        roleMapper.insert(role);
    }
    
    @Override
    public void updateRole(SysRole role) {
        roleMapper.updateById(role);
    }
    
    @Override
    public void deleteRole(Long id) {
        roleMapper.deleteById(id);
        // 同时删除角色权限关联
        rolePermissionMapper.deleteByRoleId(id);
    }
    
    @Override
    public List<SysPermission> getRolePermissions(Long roleId) {
        return permissionMapper.selectByRoleId(roleId);
    }
    
    @Override
    @Transactional
    public void setRolePermissions(Long roleId, List<Long> permissionIds) {
        // 先删除原有权限
        rolePermissionMapper.deleteByRoleId(roleId);
        
        // 添加新权限
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                SysRolePermission rp = new SysRolePermission();
                rp.setRoleId(roleId);
                rp.setPermissionId(permissionId);
                rp.setCreateTime(LocalDateTime.now());
                rolePermissionMapper.insert(rp);
            }
        }
    }
}
