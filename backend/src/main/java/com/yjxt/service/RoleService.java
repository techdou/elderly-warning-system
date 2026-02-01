package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.SysPermission;
import com.yjxt.entity.SysRole;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService {
    
    /**
     * 获取角色分页列表
     */
    Page<SysRole> getRolePage(Page<SysRole> page, String roleName, Integer status);
    
    /**
     * 获取所有角色列表
     */
    List<SysRole> getAllRoles();
    
    /**
     * 获取角色详情
     */
    SysRole getRoleById(Long id);
    
    /**
     * 根据角色编码获取角色
     */
    SysRole getRoleByCode(String roleCode);
    
    /**
     * 新增角色
     */
    void addRole(SysRole role);
    
    /**
     * 修改角色
     */
    void updateRole(SysRole role);
    
    /**
     * 删除角色
     */
    void deleteRole(Long id);
    
    /**
     * 获取角色的权限列表
     */
    List<SysPermission> getRolePermissions(Long roleId);
    
    /**
     * 设置角色权限
     */
    void setRolePermissions(Long roleId, List<Long> permissionIds);
}
