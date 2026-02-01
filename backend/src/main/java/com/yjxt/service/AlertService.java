package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.AlertEvent;
import com.yjxt.entity.AlertFamilyFeedback;
import com.yjxt.entity.AlertHandle;
import com.yjxt.entity.AlertRule;

import java.util.List;
import java.util.Map;

/**
 * 预警服务接口
 */
public interface AlertService {
    
    // ========== 预警事件相关 ==========
    
    /**
     * 获取预警事件分页列表
     */
    Page<AlertEvent> getAlertEventPage(Page<AlertEvent> page, Long elderlyId, String riskLevel, Integer status);
    
    /**
     * 获取预警事件详情
     */
    AlertEvent getAlertEventById(Long id);
    
    /**
     * 确认预警事件
     */
    void confirmAlert(Long alertId);
    
    /**
     * 处置预警事件
     */
    void handleAlert(Long alertId, AlertHandle handle);
    
    /**
     * 关闭预警事件
     */
    void closeAlert(Long alertId, String closeReason);
    
    /**
     * 获取预警统计
     */
    Map<String, Object> getAlertStatistics(Long elderlyId, String startDate, String endDate);
    
    /**
     * 获取预警处置记录列表
     */
    List<AlertHandle> getAlertHandles(Long alertId);
    
    // ========== 预警规则相关 ==========
    
    /**
     * 获取预警规则分页列表
     */
    Page<AlertRule> getAlertRulePage(Page<AlertRule> page, String indicator, Integer status);
    
    /**
     * 获取预警规则详情
     */
    AlertRule getAlertRuleById(Long id);
    
    /**
     * 新增预警规则
     */
    void addAlertRule(AlertRule rule);
    
    /**
     * 修改预警规则
     */
    void updateAlertRule(AlertRule rule);
    
    /**
     * 删除预警规则
     */
    void deleteAlertRule(Long id);
    
    /**
     * 获取所有启用的规则
     */
    List<AlertRule> getAllActiveRules();
    
    // ========== 家属反馈相关 ==========
    
    /**
     * 提交家属反馈
     */
    void submitFamilyFeedback(AlertFamilyFeedback feedback);
    
    /**
     * 获取预警的家属反馈列表
     */
    List<AlertFamilyFeedback> getFamilyFeedbacks(Long alertId);
    
    /**
     * 家属确认处理结果
     */
    void confirmAlertResult(Long alertId, Long familyUserId, Integer satisfaction, String content);
}
