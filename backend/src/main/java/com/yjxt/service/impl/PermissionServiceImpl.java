package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yjxt.entity.SysPermission;
import com.yjxt.mapper.SysPermissionMapper;
import com.yjxt.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {
    
    private final SysPermissionMapper permissionMapper;
    
    @Override
    public List<SysPermission> getPermissionTree() {
        // 获取所有权限
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getStatus, 1)
               .orderByAsc(SysPermission::getSortOrder);
        List<SysPermission> allPermissions = permissionMapper.selectList(wrapper);
        
        // 构建树形结构
        return buildTree(allPermissions);
    }
    
    private List<SysPermission> buildTree(List<SysPermission> permissions) {
        Map<Long, List<SysPermission>> groupByParent = permissions.stream()
                .collect(Collectors.groupingBy(SysPermission::getParentId));
        
        // 设置每个节点的子节点
        permissions.forEach(permission -> {
            List<SysPermission> children = groupByParent.get(permission.getId());
            permission.setChildren(children != null ? children : new ArrayList<>());
        });
        
        // 返回根节点列表
        return groupByParent.getOrDefault(0L, new ArrayList<>());
    }
    
    @Override
    public SysPermission getPermissionById(Long id) {
        return permissionMapper.selectById(id);
    }
    
    @Override
    public void addPermission(SysPermission permission) {
        if (permission.getParentId() == null) {
            permission.setParentId(0L);
        }
        if (permission.getStatus() == null) {
            permission.setStatus(1);
        }
        if (permission.getVisible() == null) {
            permission.setVisible(1);
        }
        permissionMapper.insert(permission);
    }
    
    @Override
    public void updatePermission(SysPermission permission) {
        permissionMapper.updateById(permission);
    }
    
    @Override
    public void deletePermission(Long id) {
        // 检查是否有子权限
        List<SysPermission> children = permissionMapper.selectByParentId(id);
        if (children != null && !children.isEmpty()) {
            throw new RuntimeException("存在子权限，无法删除");
        }
        permissionMapper.deleteById(id);
    }
    
    @Override
    public List<SysPermission> getChildren(Long parentId) {
        return permissionMapper.selectByParentId(parentId);
    }
}
