package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.AlertEvent;
import com.yjxt.entity.AlertFamilyFeedback;
import com.yjxt.entity.AlertHandle;
import com.yjxt.entity.AlertRule;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.mapper.AlertEventMapper;
import com.yjxt.mapper.AlertFamilyFeedbackMapper;
import com.yjxt.mapper.AlertHandleMapper;
import com.yjxt.mapper.AlertRuleMapper;
import com.yjxt.mapper.ElderlyInfoMapper;
import com.yjxt.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 预警服务实现
 */
@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {
    
    private final AlertEventMapper alertEventMapper;
    private final AlertHandleMapper alertHandleMapper;
    private final AlertRuleMapper alertRuleMapper;
    private final AlertFamilyFeedbackMapper alertFamilyFeedbackMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    
    // ========== 预警事件相关 ==========
    
    @Override
    public Page<AlertEvent> getAlertEventPage(Page<AlertEvent> page, Long elderlyId, String riskLevel, Integer status) {
        LambdaQueryWrapper<AlertEvent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(elderlyId != null, AlertEvent::getElderlyId, elderlyId)
               .eq(riskLevel != null && !riskLevel.isEmpty(), AlertEvent::getRiskLevel, riskLevel)
               .eq(status != null, AlertEvent::getStatus, status)
               .orderByDesc(AlertEvent::getAlertTime);
        Page<AlertEvent> result = alertEventMapper.selectPage(page, wrapper);
        
        // 填充老年人姓名
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            Set<Long> elderlyIds = result.getRecords().stream()
                    .map(AlertEvent::getElderlyId)
                    .collect(Collectors.toSet());
            Map<Long, String> elderlyNameMap = elderlyInfoMapper.selectBatchIds(elderlyIds).stream()
                    .collect(Collectors.toMap(ElderlyInfo::getId, ElderlyInfo::getName));
            result.getRecords().forEach(event -> 
                    event.setElderlyName(elderlyNameMap.get(event.getElderlyId())));
        }
        return result;
    }
    
    @Override
    public AlertEvent getAlertEventById(Long id) {
        return alertEventMapper.selectById(id);
    }
    
    @Override
    public void confirmAlert(Long alertId) {
        AlertEvent event = alertEventMapper.selectById(alertId);
        if (event == null) {
            throw new RuntimeException("预警事件不存在");
        }
        if (event.getStatus() != 0) {
            throw new RuntimeException("只有待处理的预警才能确认");
        }
        event.setStatus(1); // 处理中
        event.setLastHandleTime(LocalDateTime.now());
        alertEventMapper.updateById(event);
    }
    
    @Override
    @Transactional
    public void handleAlert(Long alertId, AlertHandle handle) {
        AlertEvent event = alertEventMapper.selectById(alertId);
        if (event == null) {
            throw new RuntimeException("预警事件不存在");
        }
        
        // 保存处置记录
        handle.setAlertId(alertId);
        handle.setHandlerId(com.yjxt.security.SecurityUtils.getCurrentUserId());
        handle.setHandlerType(com.yjxt.security.SecurityUtils.getCurrentRole());
        handle.setHandleTime(LocalDateTime.now());
        alertHandleMapper.insert(handle);
        
        // 更新事件状态
        event.setStatus(1); // 处理中
        event.setLastHandleTime(LocalDateTime.now());
        alertEventMapper.updateById(event);
    }
    
    @Override
    public void closeAlert(Long alertId, String closeReason) {
        AlertEvent event = alertEventMapper.selectById(alertId);
        if (event == null) {
            throw new RuntimeException("预警事件不存在");
        }
        event.setStatus(3); // 已关闭
        event.setCloseTime(LocalDateTime.now());
        event.setCloseReason(closeReason);
        alertEventMapper.updateById(event);
    }
    
    @Override
    public Map<String, Object> getAlertStatistics(Long elderlyId, String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<AlertEvent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(elderlyId != null, AlertEvent::getElderlyId, elderlyId);
        
        // 总预警数
        Long totalCount = alertEventMapper.selectCount(wrapper);
        stats.put("totalCount", totalCount);
        
        // 按状态统计
        wrapper.clear();
        wrapper.eq(elderlyId != null, AlertEvent::getElderlyId, elderlyId)
               .eq(AlertEvent::getStatus, 0);
        Long pendingCount = alertEventMapper.selectCount(wrapper);
        stats.put("pendingCount", pendingCount);
        
        wrapper.clear();
        wrapper.eq(elderlyId != null, AlertEvent::getElderlyId, elderlyId)
               .eq(AlertEvent::getStatus, 1);
        Long processingCount = alertEventMapper.selectCount(wrapper);
        stats.put("processingCount", processingCount);
        
        wrapper.clear();
        wrapper.eq(elderlyId != null, AlertEvent::getElderlyId, elderlyId)
               .in(AlertEvent::getStatus, 2, 3);
        Long closedCount = alertEventMapper.selectCount(wrapper);
        stats.put("closedCount", closedCount);
        
        // 按风险等级统计（待处理的）
        wrapper.clear();
        wrapper.eq(elderlyId != null, AlertEvent::getElderlyId, elderlyId)
               .eq(AlertEvent::getRiskLevel, "high")
               .eq(AlertEvent::getStatus, 0);
        Long highRiskCount = alertEventMapper.selectCount(wrapper);
        stats.put("highRiskCount", highRiskCount);
        stats.put("high", highRiskCount); // 前端期望字段
        
        wrapper.clear();
        wrapper.eq(elderlyId != null, AlertEvent::getElderlyId, elderlyId)
               .eq(AlertEvent::getRiskLevel, "medium")
               .eq(AlertEvent::getStatus, 0);
        Long mediumRiskCount = alertEventMapper.selectCount(wrapper);
        stats.put("mediumRiskCount", mediumRiskCount);
        stats.put("medium", mediumRiskCount); // 前端期望字段
        
        wrapper.clear();
        wrapper.eq(elderlyId != null, AlertEvent::getElderlyId, elderlyId)
               .eq(AlertEvent::getRiskLevel, "low")
               .eq(AlertEvent::getStatus, 0);
        Long lowRiskCount = alertEventMapper.selectCount(wrapper);
        stats.put("lowRiskCount", lowRiskCount);
        stats.put("low", lowRiskCount); // 前端期望字段
        
        // 今日已处理
        wrapper.clear();
        wrapper.eq(elderlyId != null, AlertEvent::getElderlyId, elderlyId)
               .in(AlertEvent::getStatus, 2, 3)
               .ge(AlertEvent::getLastHandleTime, LocalDate.now().atStartOfDay());
        Long todayHandled = alertEventMapper.selectCount(wrapper);
        stats.put("handled", todayHandled); // 前端期望字段
        
        return stats;
    }
    
    @Override
    public List<AlertHandle> getAlertHandles(Long alertId) {
        return alertHandleMapper.selectByAlertId(alertId);
    }
    
    // ========== 预警规则相关 ==========
    
    @Override
    public Page<AlertRule> getAlertRulePage(Page<AlertRule> page, String indicator, Integer status) {
        LambdaQueryWrapper<AlertRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(indicator != null, AlertRule::getIndicator, indicator)
               .eq(status != null, AlertRule::getStatus, status)
               .orderByDesc(AlertRule::getPriority);
        return alertRuleMapper.selectPage(page, wrapper);
    }
    
    @Override
    public AlertRule getAlertRuleById(Long id) {
        return alertRuleMapper.selectById(id);
    }
    
    @Override
    public void addAlertRule(AlertRule rule) {
        if (rule.getStatus() == null) {
            rule.setStatus(1); // 启用
        }
        if (rule.getPriority() == null) {
            rule.setPriority(0);
        }
        alertRuleMapper.insert(rule);
    }
    
    @Override
    public void updateAlertRule(AlertRule rule) {
        alertRuleMapper.updateById(rule);
    }
    
    @Override
    public void deleteAlertRule(Long id) {
        alertRuleMapper.deleteById(id);
    }
    
    @Override
    public List<AlertRule> getAllActiveRules() {
        return alertRuleMapper.selectAllActive();
    }
    
    // ========== 家属反馈相关 ==========
    
    @Override
    public void submitFamilyFeedback(AlertFamilyFeedback feedback) {
        AlertEvent event = alertEventMapper.selectById(feedback.getAlertId());
        if (event == null) {
            throw new RuntimeException("预警事件不存在");
        }
        feedback.setElderlyId(event.getElderlyId());
        feedback.setFeedbackTime(LocalDateTime.now());
        alertFamilyFeedbackMapper.insert(feedback);
    }
    
    @Override
    public List<AlertFamilyFeedback> getFamilyFeedbacks(Long alertId) {
        return alertFamilyFeedbackMapper.selectByAlertId(alertId);
    }
    
    @Override
    @Transactional
    public void confirmAlertResult(Long alertId, Long familyUserId, Integer satisfaction, String content) {
        AlertEvent event = alertEventMapper.selectById(alertId);
        if (event == null) {
            throw new RuntimeException("预警事件不存在");
        }
        
        AlertFamilyFeedback feedback = new AlertFamilyFeedback();
        feedback.setAlertId(alertId);
        feedback.setFamilyUserId(familyUserId);
        feedback.setElderlyId(event.getElderlyId());
        feedback.setFeedbackType(1); // 确认处理结果
        feedback.setIsConfirmed(1);
        feedback.setSatisfaction(satisfaction);
        feedback.setFeedbackContent(content);
        feedback.setFeedbackTime(LocalDateTime.now());
        alertFamilyFeedbackMapper.insert(feedback);
        
        // 如果预警处于处理中状态，且家属已确认，更新为已完成
        if (event.getStatus() == 1) {
            event.setStatus(2); // 已完成
            alertEventMapper.updateById(event);
        }
    }
}
