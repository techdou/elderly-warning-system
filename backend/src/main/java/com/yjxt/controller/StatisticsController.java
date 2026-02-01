package com.yjxt.controller;

import com.yjxt.common.Result;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 统计数据控制器
 */
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    /**
     * 获取医生首页统计数据
     */
    @GetMapping("/doctor/dashboard")
    public Result<Map<String, Object>> getDoctorDashboardStats(@RequestParam(required = false) String timeRange) {
        Long doctorId = SecurityUtils.getCurrentUserId();
        Map<String, Object> stats = statisticsService.getDoctorDashboardStats(doctorId, timeRange);
        return Result.success(stats);
    }
    
    /**
     * 获取管理员首页统计数据
     */
    @GetMapping("/admin/dashboard")
    public Result<Map<String, Object>> getAdminDashboardStats() {
        Map<String, Object> stats = statisticsService.getAdminDashboardStats();
        return Result.success(stats);
    }
    
    /**
     * 获取家属首页统计数据
     */
    @GetMapping("/family/dashboard")
    public Result<Map<String, Object>> getFamilyDashboardStats() {
        Long familyUserId = SecurityUtils.getCurrentUserId();
        Map<String, Object> stats = statisticsService.getFamilyDashboardStats(familyUserId);
        return Result.success(stats);
    }
    
    /**
     * 获取随访员首页统计数据
     */
    @GetMapping("/followup/dashboard")
    public Result<Map<String, Object>> getFollowupDashboardStats() {
        Long workerId = SecurityUtils.getCurrentUserId();
        Map<String, Object> stats = statisticsService.getFollowupDashboardStats(workerId);
        return Result.success(stats);
    }
    
    /**
     * 获取系统统计概览
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getSystemOverview(@RequestParam(required = false) String timeRange) {
        Map<String, Object> stats = statisticsService.getSystemOverview(timeRange);
        return Result.success(stats);
    }
    
    /**
     * 获取预警统计数据
     */
    @GetMapping("/alert")
    public Result<Map<String, Object>> getAlertStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> stats = statisticsService.getAlertStatistics(startDate, endDate);
        return Result.success(stats);
    }
    
    /**
     * 获取随访统计数据
     */
    @GetMapping("/followup")
    public Result<Map<String, Object>> getFollowupStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> stats = statisticsService.getFollowupStatistics(startDate, endDate);
        return Result.success(stats);
    }
}
