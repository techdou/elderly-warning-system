package com.yjxt.controller;

import com.yjxt.common.Result;
import com.yjxt.entity.SysPermission;
import com.yjxt.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 */
@RestController
@RequestMapping("/permission")
@RequiredArgsConstructor
@PreAuthorize("hasRole('admin')")
public class PermissionController {
    
    private final PermissionService permissionService;
    
    /**
     * 获取权限树形结构
     */
    @GetMapping("/tree")
    public Result<List<SysPermission>> tree() {
        List<SysPermission> tree = permissionService.getPermissionTree();
        return Result.success(tree);
    }
    
    /**
     * 获取权限详情
     */
    @GetMapping("/{id}")
    public Result<SysPermission> getById(@PathVariable Long id) {
        SysPermission permission = permissionService.getPermissionById(id);
        return Result.success(permission);
    }
    
    /**
     * 新增权限
     */
    @PostMapping
    public Result<Void> add(@RequestBody SysPermission permission) {
        permissionService.addPermission(permission);
        return Result.success();
    }
    
    /**
     * 修改权限
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysPermission permission) {
        permission.setId(id);
        permissionService.updatePermission(permission);
        return Result.success();
    }
    
    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success();
    }
    
    /**
     * 获取子权限列表
     */
    @GetMapping("/children/{parentId}")
    public Result<List<SysPermission>> getChildren(@PathVariable Long parentId) {
        List<SysPermission> children = permissionService.getChildren(parentId);
        return Result.success(children);
    }
}
