package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.AlertEvent;
import com.yjxt.entity.AlertFamilyFeedback;
import com.yjxt.entity.AlertHandle;
import com.yjxt.entity.AlertRule;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 预警事件控制器
 */
@RestController
@RequestMapping("/alert")
@RequiredArgsConstructor
public class AlertController {
    
    private final AlertService alertService;
    
    // ========== 预警事件相关 ==========
    
    /**
     * 获取预警事件列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<AlertEvent>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) Integer status) {
        Page<AlertEvent> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<AlertEvent> result = alertService.getAlertEventPage(page, elderlyId, riskLevel, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取预警事件详情
     */
    @GetMapping("/{id}")
    public Result<AlertEvent> getById(@PathVariable Long id) {
        AlertEvent alert = alertService.getAlertEventById(id);
        return Result.success(alert);
    }
    
    /**
     * 处置预警事件
     */
    @PostMapping("/{id}/handle")
    public Result<Void> handle(@PathVariable Long id, @RequestBody AlertHandle handleInfo) {
        alertService.handleAlert(id, handleInfo);
        return Result.success();
    }
    
    /**
     * 确认预警事件
     */
    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        alertService.confirmAlert(id);
        return Result.success();
    }
    
    /**
     * 关闭预警事件
     */
    @PutMapping("/{id}/close")
    public Result<Void> close(@PathVariable Long id, @RequestBody Map<String, String> params) {
        alertService.closeAlert(id, params.get("reason"));
        return Result.success();
    }
    
    /**
     * 获取预警统计
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics(
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> stats = alertService.getAlertStatistics(elderlyId, startDate, endDate);
        return Result.success(stats);
    }
    
    /**
     * 获取预警处置记录列表
     */
    @GetMapping("/{alertId}/handles")
    public Result<List<AlertHandle>> getHandles(@PathVariable Long alertId) {
        List<AlertHandle> handles = alertService.getAlertHandles(alertId);
        return Result.success(handles);
    }
    
    // ========== 预警规则相关 ==========
    
    /**
     * 获取预警规则列表
     */
    @GetMapping("/rule/list")
    public Result<PageResult<AlertRule>> ruleList(
            PageQuery pageQuery,
            @RequestParam(required = false) String indicator,
            @RequestParam(required = false) Integer status) {
        Page<AlertRule> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<AlertRule> result = alertService.getAlertRulePage(page, indicator, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取预警规则详情
     */
    @GetMapping("/rule/{id}")
    public Result<AlertRule> getRuleById(@PathVariable Long id) {
        AlertRule rule = alertService.getAlertRuleById(id);
        return Result.success(rule);
    }
    
    /**
     * 新增预警规则
     */
    @PostMapping("/rule")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> addRule(@RequestBody AlertRule rule) {
        alertService.addAlertRule(rule);
        return Result.success();
    }
    
    /**
     * 修改预警规则
     */
    @PutMapping("/rule/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> updateRule(@PathVariable Long id, @RequestBody AlertRule rule) {
        rule.setId(id);
        alertService.updateAlertRule(rule);
        return Result.success();
    }
    
    /**
     * 删除预警规则
     */
    @DeleteMapping("/rule/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> deleteRule(@PathVariable Long id) {
        alertService.deleteAlertRule(id);
        return Result.success();
    }
    
    // ========== 家属反馈相关 ==========
    
    /**
     * 提交家属反馈
     */
    @PostMapping("/{alertId}/feedback")
    public Result<Void> submitFeedback(@PathVariable Long alertId, @RequestBody AlertFamilyFeedback feedback) {
        Long familyUserId = SecurityUtils.getCurrentUserId();
        feedback.setAlertId(alertId);
        feedback.setFamilyUserId(familyUserId);
        alertService.submitFamilyFeedback(feedback);
        return Result.success();
    }
    
    /**
     * 获取预警的家属反馈列表
     */
    @GetMapping("/{alertId}/feedbacks")
    public Result<List<AlertFamilyFeedback>> getFeedbacks(@PathVariable Long alertId) {
        List<AlertFamilyFeedback> feedbacks = alertService.getFamilyFeedbacks(alertId);
        return Result.success(feedbacks);
    }
    
    /**
     * 家属确认处理结果
     */
    @PostMapping("/{alertId}/confirm-result")
    public Result<Void> confirmResult(@PathVariable Long alertId, @RequestBody Map<String, Object> params) {
        Long familyUserId = SecurityUtils.getCurrentUserId();
        Integer satisfaction = params.get("satisfaction") != null ? 
            Integer.valueOf(params.get("satisfaction").toString()) : null;
        String content = (String) params.get("content");
        alertService.confirmAlertResult(alertId, familyUserId, satisfaction, content);
        return Result.success();
    }
}
