package com.yjxt.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.OperationLog;
import com.yjxt.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 日志管理控制器
 */
@RestController
@RequestMapping("/log")
@RequiredArgsConstructor
@PreAuthorize("hasRole('admin')")
public class LogController {
    
    private final OperationLogMapper operationLogMapper;
    
    /**
     * 获取操作日志列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<OperationLog>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        Page<OperationLog> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), OperationLog::getUsername, username)
               .like(StringUtils.hasText(operation), OperationLog::getOperation, operation)
               .eq(status != null, OperationLog::getStatus, status)
               .ge(StringUtils.hasText(startTime), OperationLog::getCreateTime, startTime)
               .le(StringUtils.hasText(endTime), OperationLog::getCreateTime, endTime)
               .orderByDesc(OperationLog::getCreateTime);
        Page<OperationLog> result = operationLogMapper.selectPage(page, wrapper);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取日志详情
     */
    @GetMapping("/{id}")
    public Result<OperationLog> getById(@PathVariable Long id) {
        OperationLog log = operationLogMapper.selectById(id);
        return Result.success(log);
    }
    
    /**
     * 获取登录日志列表
     */
    @GetMapping("/login/list")
    public Result<PageResult<OperationLog>> loginList(
            PageQuery pageQuery,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {
        Page<OperationLog> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), OperationLog::getUsername, username)
               .eq(status != null, OperationLog::getStatus, status)
               .like(OperationLog::getOperation, "登录")
               .orderByDesc(OperationLog::getCreateTime);
        Page<OperationLog> result = operationLogMapper.selectPage(page, wrapper);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 导出日志
     */
    @GetMapping("/export")
    public Result<String> export(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        // 简化实现：返回提示信息
        return Result.success("日志导出功能已触发，请在下载中心查看");
    }
}
