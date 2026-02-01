package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.SysUser;
import com.yjxt.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@PreAuthorize("hasRole('admin')")
public class UserController {
    
    private final UserService userService;
    
    /**
     * 获取用户列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) Integer status) {
        Page<SysUser> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<SysUser> result = userService.getUserPage(page, username, realName, roleCode, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.getUserById(id);
        return Result.success(user);
    }
    
    /**
     * 新增用户
     */
    @PostMapping
    public Result<Void> add(@RequestBody SysUser user) {
        userService.addUser(user);
        return Result.success();
    }
    
    /**
     * 修改用户
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        userService.updateUser(user);
        return Result.success();
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
    
    /**
     * 修改用户状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        userService.updateUserStatus(id, status);
        return Result.success();
    }
    
    /**
     * 重置密码
     */
    @PostMapping("/{id}/resetPassword")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String newPassword = body != null ? body.get("password") : null;
        userService.resetPassword(id, newPassword);
        return Result.success();
    }
}
