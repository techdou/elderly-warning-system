package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.FollowupRecord;
import com.yjxt.entity.FollowupTask;
import com.yjxt.entity.WorkLog;
import com.yjxt.entity.HomeService;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.FollowupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 随访管理控制器
 */
@RestController
@RequestMapping("/followup")
@RequiredArgsConstructor
public class FollowupController {
    
    private final FollowupService followupService;
    
    // ========== 随访任务相关 ==========
    
    /**
     * 获取随访任务列表
     */
    @GetMapping("/task/list")
    public Result<PageResult<FollowupTask>> getTaskList(
            PageQuery pageQuery,
            @RequestParam(required = false) Long workerId,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer taskType) {
        Page<FollowupTask> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<FollowupTask> result = followupService.getTaskPage(page, workerId, elderlyId, status, taskType);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取随访任务详情
     */
    @GetMapping("/task/{id}")
    public Result<FollowupTask> getTaskDetail(@PathVariable Long id) {
        FollowupTask task = followupService.getTaskById(id);
        return Result.success(task);
    }
    
    /**
     * 新增随访任务
     */
    @PostMapping("/task")
    public Result<Void> addTask(@RequestBody FollowupTask task) {
        // 如果没有传递workerId，使用当前登录用户ID
        if (task.getWorkerId() == null) {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            if (currentUserId == null) {
                return Result.error("无法获取当前用户信息，请重新登录");
            }
            task.setWorkerId(currentUserId);
        }
        followupService.addTask(task);
        return Result.success();
    }
    
    /**
     * 修改随访任务
     */
    @PutMapping("/task/{id}")
    public Result<Void> updateTask(@PathVariable Long id, @RequestBody FollowupTask task) {
        task.setId(id);
        followupService.updateTask(task);
        return Result.success();
    }
    
    /**
     * 开始执行任务
     */
    @PostMapping("/task/{id}/start")
    public Result<Void> startTask(@PathVariable Long id) {
        followupService.startTask(id);
        return Result.success();
    }
    
    /**
     * 完成随访任务
     */
    @PostMapping("/task/{id}/complete")
    public Result<Void> completeTask(@PathVariable Long id, @RequestBody(required = false) FollowupRecord record) {
        followupService.completeTask(id, record);
        return Result.success();
    }
    
    /**
     * 取消随访任务
     */
    @PostMapping("/task/{id}/cancel")
    public Result<Void> cancelTask(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        followupService.cancelTask(id, reason);
        return Result.success();
    }
    
    // ========== 随访记录相关 ==========
    
    /**
     * 获取随访记录列表
     */
    @GetMapping("/record/list")
    public Result<PageResult<FollowupRecord>> getRecordList(
            PageQuery pageQuery,
            @RequestParam(required = false) Long workerId,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) Integer followupMethod) {
        Page<FollowupRecord> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<FollowupRecord> result = followupService.getRecordPage(page, workerId, elderlyId, followupMethod);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取随访记录详情
     */
    @GetMapping("/record/{id}")
    public Result<FollowupRecord> getRecordDetail(@PathVariable Long id) {
        FollowupRecord record = followupService.getRecordById(id);
        return Result.success(record);
    }
    
    /**
     * 新增随访记录
     */
    @PostMapping("/record")
    public Result<Void> addRecord(@RequestBody FollowupRecord record) {
        followupService.addRecord(record);
        return Result.success();
    }
    
    // ========== 工作统计相关 ==========
    
    /**
     * 获取工作统计
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long workerId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        // 如果没有传递workerId，使用当前登录用户ID
        if (workerId == null) {
            workerId = SecurityUtils.getCurrentUserId();
        }
        Map<String, Object> stats = followupService.getWorkStatistics(workerId, startDate, endDate);
        return Result.success(stats);
    }
    
    // ========== 工作日志相关 ==========
    
    /**
     * 获取工作日志列表
     */
    @GetMapping("/worklog/list")
    public Result<PageResult<WorkLog>> getWorkLogList(
            PageQuery pageQuery,
            @RequestParam(required = false) Long workerId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer logType) {
        // 如果没有传递workerId，使用当前登录用户ID
        if (workerId == null) {
            workerId = SecurityUtils.getCurrentUserId();
        }
        Page<WorkLog> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<WorkLog> result = followupService.getWorkLogPage(page, workerId, startDate, endDate, logType);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取工作日志详情
     */
    @GetMapping("/worklog/{id}")
    public Result<WorkLog> getWorkLogDetail(@PathVariable Long id) {
        WorkLog workLog = followupService.getWorkLogById(id);
        return Result.success(workLog);
    }
    
    /**
     * 新增工作日志
     */
    @PostMapping("/worklog")
    public Result<Void> addWorkLog(@RequestBody WorkLog workLog) {
        // 设置当前用户ID
        if (workLog.getWorkerId() == null) {
            workLog.setWorkerId(SecurityUtils.getCurrentUserId());
        }
        followupService.addWorkLog(workLog);
        return Result.success();
    }
    
    /**
     * 修改工作日志
     */
    @PutMapping("/worklog/{id}")
    public Result<Void> updateWorkLog(@PathVariable Long id, @RequestBody WorkLog workLog) {
        workLog.setId(id);
        followupService.updateWorkLog(workLog);
        return Result.success();
    }
    
    /**
     * 删除工作日志
     */
    @DeleteMapping("/worklog/{id}")
    public Result<Void> deleteWorkLog(@PathVariable Long id) {
        followupService.deleteWorkLog(id);
        return Result.success();
    }
    
    // ========== 上门服务相关 ==========
    
    /**
     * 获取上门服务列表
     */
    @GetMapping("/service/list")
    public Result<PageResult<HomeService>> getServiceList(
            PageQuery pageQuery,
            @RequestParam(required = false) Long workerId,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) Integer serviceType,
            @RequestParam(required = false) Integer status) {
        // 如果没有传递workerId，使用当前登录用户ID
        if (workerId == null) {
            workerId = SecurityUtils.getCurrentUserId();
        }
        Page<HomeService> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<HomeService> result = followupService.getHomeServicePage(page, workerId, elderlyId, elderlyName, serviceType, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取上门服务详情
     */
    @GetMapping("/service/{id}")
    public Result<HomeService> getServiceDetail(@PathVariable Long id) {
        HomeService service = followupService.getHomeServiceById(id);
        return Result.success(service);
    }
    
    /**
     * 新增上门服务
     */
    @PostMapping("/service")
    public Result<Void> addService(@RequestBody HomeService service) {
        // 设置当前用户ID作为随访人员
        if (service.getWorkerId() == null) {
            service.setWorkerId(SecurityUtils.getCurrentUserId());
        }
        followupService.addHomeService(service);
        return Result.success();
    }
    
    /**
     * 开始上门服务
     */
    @PostMapping("/service/{id}/start")
    public Result<Void> startService(@PathVariable Long id) {
        followupService.startHomeService(id);
        return Result.success();
    }
    
    /**
     * 完成上门服务
     */
    @PostMapping("/service/{id}/complete")
    public Result<Void> completeService(@PathVariable Long id, @RequestBody HomeService result) {
        followupService.completeHomeService(id, result);
        return Result.success();
    }
    
    /**
     * 取消上门服务
     */
    @PostMapping("/service/{id}/cancel")
    public Result<Void> cancelService(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        followupService.cancelHomeService(id, reason);
        return Result.success();
    }
}
