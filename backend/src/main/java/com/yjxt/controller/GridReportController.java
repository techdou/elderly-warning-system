package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.GridReport;
import com.yjxt.entity.GridWorker;
import com.yjxt.mapper.GridWorkerMapper;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.GridReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 网格员上报控制器
 */
@RestController
@RequestMapping("/grid-report")
@RequiredArgsConstructor
public class GridReportController {
    
    private final GridReportService gridReportService;
    private final GridWorkerMapper gridWorkerMapper;
    
    /**
     * 小区级网格员：创建上报
     */
    @PostMapping
    public Result<Void> create(@RequestBody GridReport report) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 获取当前用户的网格员信息
        GridWorker worker = gridWorkerMapper.selectByUserId(userId);
        if (worker == null) {
            return Result.error("您不是网格员，无法上报");
        }
        
        report.setReportWorkerId(worker.getId());
        gridReportService.createReport(report);
        return Result.success();
    }
    
    /**
     * 获取我发起的上报列表
     */
    @GetMapping("/my-created")
    public Result<PageResult<GridReport>> myCreated(PageQuery pageQuery) {
        Long userId = SecurityUtils.getCurrentUserId();
        GridWorker worker = gridWorkerMapper.selectByUserId(userId);
        
        if (worker == null) {
            return Result.success(PageResult.of(new Page<>()));
        }
        
        Page<GridReport> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<GridReport> result = gridReportService.getMyReports(page, worker.getId());
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 社区级管理员：查看待处理的上报
     */
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('grid_admin', 'admin')")
    public Result<PageResult<GridReport>> pending(PageQuery pageQuery) {
        String role = SecurityUtils.getCurrentRole();
        Page<GridReport> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        
        if ("admin".equals(role)) {
            // 管理员查看所有待处理
            Page<GridReport> result = gridReportService.getAllReports(page, 0);
            return Result.success(PageResult.of(result));
        }
        
        // 社区级管理员查看本社区的
        Long userId = SecurityUtils.getCurrentUserId();
        GridWorker worker = gridWorkerMapper.selectByUserId(userId);
        
        if (worker == null || worker.getCommunityId() == null) {
            return Result.success(PageResult.of(new Page<>()));
        }
        
        Page<GridReport> result = gridReportService.getPendingReports(page, worker.getCommunityId());
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取上报详情
     */
    @GetMapping("/{id}")
    public Result<GridReport> getById(@PathVariable Long id) {
        GridReport report = gridReportService.getReportById(id);
        return Result.success(report);
    }
    
    /**
     * 处理上报（社区管理员）
     */
    @PutMapping("/{id}/handle")
    @PreAuthorize("hasAnyRole('grid_admin', 'admin')")
    public Result<Void> handle(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Long userId = SecurityUtils.getCurrentUserId();
        Integer status = (Integer) params.get("status");
        String handleResult = (String) params.get("handleResult");
        
        // 获取处理人网格员ID
        GridWorker worker = gridWorkerMapper.selectByUserId(userId);
        Long handlerId = worker != null ? worker.getId() : null;
        
        gridReportService.handleReport(id, handlerId, status, handleResult);
        return Result.success();
    }
}
