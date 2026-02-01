package com.yjxt.service;

import com.yjxt.entity.SysPermission;

import java.util.List;

/**
 * 权限服务接口
 */
public interface PermissionService {
    
    /**
     * 获取权限树形结构
     */
    List<SysPermission> getPermissionTree();
    
    /**
     * 获取权限详情
     */
    SysPermission getPermissionById(Long id);
    
    /**
     * 新增权限
     */
    void addPermission(SysPermission permission);
    
    /**
     * 修改权限
     */
    void updatePermission(SysPermission permission);
    
    /**
     * 删除权限
     */
    void deletePermission(Long id);
    
    /**
     * 获取子权限列表
     */
    List<SysPermission> getChildren(Long parentId);
}
