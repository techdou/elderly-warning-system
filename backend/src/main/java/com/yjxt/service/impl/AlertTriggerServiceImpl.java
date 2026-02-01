package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yjxt.entity.*;
import com.yjxt.mapper.*;
import com.yjxt.service.AlertTriggerService;
import com.yjxt.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 预警自动触发服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertTriggerServiceImpl implements AlertTriggerService {
    
    private final AlertRuleMapper alertRuleMapper;
    private final AlertEventMapper alertEventMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final GridWorkerMapper gridWorkerMapper;
    private final SysUserMapper sysUserMapper;
    private final NotificationService notificationService;
    private final FamilyBindingMapper familyBindingMapper;
    
    @Override
    @Transactional
    public List<AlertEvent> checkAndTriggerAlert(HealthRecord healthRecord) {
        List<AlertEvent> triggeredAlerts = new ArrayList<>();
        
        if (healthRecord == null || healthRecord.getElderlyId() == null) {
            return triggeredAlerts;
        }
        
        // 获取所有启用的预警规则
        List<AlertRule> activeRules = alertRuleMapper.selectAllActive();
        
        for (AlertRule rule : activeRules) {
            BigDecimal value = getIndicatorValue(healthRecord, rule.getIndicator());
            if (value == null) {
                continue;
            }
            
            // 检查是否触发规则
            if (checkRule(value, rule)) {
                AlertEvent event = createAlertEvent(healthRecord, rule, value);
                alertEventMapper.insert(event);
                triggeredAlerts.add(event);
                
                log.info("预警触发: 老年人ID={}, 规则={}, 指标={}, 值={}, 风险等级={}", 
                    healthRecord.getElderlyId(), rule.getRuleName(), 
                    rule.getIndicator(), value, rule.getRiskLevel());
                
                // 自动派单
                dispatchAlert(event);
            }
        }
        
        return triggeredAlerts;
    }
    
    /**
     * 获取健康记录中指定指标的值
     */
    private BigDecimal getIndicatorValue(HealthRecord record, String indicator) {
        if (indicator == null) {
            return null;
        }
        switch (indicator) {
            case "blood_pressure_high":
                return record.getBloodPressureHigh() != null ? 
                    BigDecimal.valueOf(record.getBloodPressureHigh()) : null;
            case "blood_pressure_low":
                return record.getBloodPressureLow() != null ? 
                    BigDecimal.valueOf(record.getBloodPressureLow()) : null;
            case "blood_sugar":
                return record.getBloodSugar();
            case "heart_rate":
                return record.getHeartRate() != null ? 
                    BigDecimal.valueOf(record.getHeartRate()) : null;
            case "temperature":
                return record.getTemperature();
            case "blood_oxygen":
                return record.getBloodOxygen() != null ? 
                    BigDecimal.valueOf(record.getBloodOxygen()) : null;
            default:
                return null;
        }
    }
    
    /**
     * 检查值是否触发规则
     */
    private boolean checkRule(BigDecimal value, AlertRule rule) {
        if (value == null || rule.getOperator() == null) {
            return false;
        }
        
        BigDecimal min = rule.getThresholdMin();
        BigDecimal max = rule.getThresholdMax();
        
        switch (rule.getOperator()) {
            case "gt":
                return min != null && value.compareTo(min) > 0;
            case "gte":
                return min != null && value.compareTo(min) >= 0;
            case "lt":
                return min != null && value.compareTo(min) < 0;
            case "lte":
                return min != null && value.compareTo(min) <= 0;
            case "eq":
                return min != null && value.compareTo(min) == 0;
            case "between":
                return min != null && max != null && 
                       value.compareTo(min) >= 0 && value.compareTo(max) < 0;
            default:
                return false;
        }
    }
    
    /**
     * 创建预警事件
     */
    private AlertEvent createAlertEvent(HealthRecord healthRecord, AlertRule rule, BigDecimal value) {
        AlertEvent event = new AlertEvent();
        event.setElderlyId(healthRecord.getElderlyId());
        event.setRuleId(rule.getId());
        event.setHealthRecordId(healthRecord.getId());
        event.setAlertType(rule.getIndicator());
        event.setRiskLevel(rule.getRiskLevel());
        event.setTitle(rule.getRuleName());
        event.setDescription(rule.getAlertMessage());
        event.setTriggerValue(value.toString());
        event.setThresholdRange(buildThresholdRange(rule));
        event.setAlertTime(LocalDateTime.now());
        event.setStatus(0); // 待处理
        event.setAiSuggestion(rule.getSuggestion());
        return event;
    }
    
    /**
     * 构建阈值范围描述
     */
    private String buildThresholdRange(AlertRule rule) {
        StringBuilder sb = new StringBuilder();
        switch (rule.getOperator()) {
            case "gt":
                sb.append("> ").append(rule.getThresholdMin());
                break;
            case "gte":
                sb.append(">= ").append(rule.getThresholdMin());
                break;
            case "lt":
                sb.append("< ").append(rule.getThresholdMin());
                break;
            case "lte":
                sb.append("<= ").append(rule.getThresholdMin());
                break;
            case "eq":
                sb.append("= ").append(rule.getThresholdMin());
                break;
            case "between":
                sb.append(rule.getThresholdMin()).append(" - ").append(rule.getThresholdMax());
                break;
        }
        return sb.toString();
    }
    
    @Override
    public void dispatchAlert(AlertEvent alertEvent) {
        if (alertEvent == null || alertEvent.getElderlyId() == null) {
            return;
        }
        
        // 获取老年人信息
        ElderlyInfo elderly = elderlyInfoMapper.selectById(alertEvent.getElderlyId());
        if (elderly == null) {
            log.warn("派单失败：找不到老年人信息, elderlyId={}", alertEvent.getElderlyId());
            return;
        }
        
        String riskLevel = alertEvent.getRiskLevel();
        String elderlyName = elderly.getName();
        Integer priority = "high".equals(riskLevel) ? 3 : ("medium".equals(riskLevel) ? 2 : 1);
        
        // 获取网格随访员
        Long gridWorkerId = elderly.getGridWorkerId();
        Long followupUserId = null;
        if (gridWorkerId != null) {
            GridWorker worker = gridWorkerMapper.selectById(gridWorkerId);
            if (worker != null) {
                followupUserId = worker.getUserId();
            }
        }
        
        // 发送通知给随访员
        if (followupUserId != null) {
            notificationService.sendAlertNotification(
                followupUserId,
                alertEvent.getId(),
                "【" + getRiskLevelText(riskLevel) + "】" + alertEvent.getTitle(),
                "老年人：" + elderlyName + "，" + alertEvent.getDescription(),
                priority
            );
            log.info("已发送预警通知给随访员: userId={}", followupUserId);
        }
        
        // 高风险需要额外通知医生
        if ("high".equals(riskLevel)) {
            // 查找医生用户
            LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUser::getRoleCode, "doctor")
                   .eq(SysUser::getStatus, 1)
                   .eq(SysUser::getDeleted, 0)
                   .last("LIMIT 1");
            SysUser doctor = sysUserMapper.selectOne(wrapper);
            if (doctor != null) {
                notificationService.sendAlertNotification(
                    doctor.getId(),
                    alertEvent.getId(),
                    "【高风险预警】" + alertEvent.getTitle(),
                    "老年人：" + elderlyName + "，" + alertEvent.getDescription() + "，请及时处理！",
                    3
                );
                log.info("已发送预警通知给医生: userId={}", doctor.getId());
            }
        }
        
        // 通知家属
        LambdaQueryWrapper<FamilyBinding> familyWrapper = new LambdaQueryWrapper<>();
        familyWrapper.eq(FamilyBinding::getElderlyId, alertEvent.getElderlyId())
                     .eq(FamilyBinding::getStatus, 1)
                     .eq(FamilyBinding::getDeleted, 0);
        List<FamilyBinding> families = familyBindingMapper.selectList(familyWrapper);
        for (FamilyBinding family : families) {
            notificationService.sendAlertNotification(
                family.getFamilyUserId(),
                alertEvent.getId(),
                "【健康预警】" + alertEvent.getTitle(),
                "您的亲属" + elderlyName + alertEvent.getDescription() + "，请关注处理情况。",
                priority
            );
            log.info("已发送预警通知给家属: userId={}", family.getFamilyUserId());
        }
        
        log.info("预警派单完成: alertId={}, riskLevel={}", alertEvent.getId(), riskLevel);
    }
    
    /**
     * 获取风险等级文本
     */
    private String getRiskLevelText(String riskLevel) {
        switch (riskLevel) {
            case "high":
                return "高风险";
            case "medium":
                return "中风险";
            case "low":
                return "低风险";
            default:
                return "风险";
        }
    }
}
