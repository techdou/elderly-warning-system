package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.SysPermission;
import com.yjxt.entity.SysRole;
import com.yjxt.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
@PreAuthorize("hasRole('admin')")
public class RoleController {
    
    private final RoleService roleService;
    
    /**
     * 获取角色列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status) {
        Page<SysRole> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<SysRole> result = roleService.getRolePage(page, roleName, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取所有角色（下拉列表用）
     */
    @GetMapping("/all")
    public Result<List<SysRole>> all() {
        List<SysRole> roles = roleService.getAllRoles();
        return Result.success(roles);
    }
    
    /**
     * 获取角色详情
     */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        SysRole role = roleService.getRoleById(id);
        return Result.success(role);
    }
    
    /**
     * 新增角色
     */
    @PostMapping
    public Result<Void> add(@RequestBody SysRole role) {
        roleService.addRole(role);
        return Result.success();
    }
    
    /**
     * 修改角色
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        roleService.updateRole(role);
        return Result.success();
    }
    
    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success();
    }
    
    /**
     * 获取角色权限列表
     */
    @GetMapping("/{id}/permissions")
    public Result<List<SysPermission>> getPermissions(@PathVariable Long id) {
        List<SysPermission> permissions = roleService.getRolePermissions(id);
        return Result.success(permissions);
    }
    
    /**
     * 设置角色权限
     */
    @PostMapping("/{id}/permissions")
    public Result<Void> setPermissions(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        List<Long> permissionIds = body.get("permissionIds");
        roleService.setRolePermissions(id, permissionIds);
        return Result.success();
    }
}
