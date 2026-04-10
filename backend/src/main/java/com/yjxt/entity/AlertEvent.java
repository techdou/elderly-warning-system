package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 预警事件实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alert_event")
public class AlertEvent extends BaseEntity {
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 预警规则ID
     */
    private Long ruleId;
    
    /**
     * 关联健康记录ID
     */
    private Long healthRecordId;
    
    /**
     * 预警类型（blood_pressure-血压，blood_sugar-血糖，heart_rate-心率，etc）
     */
    private String alertType;
    
    /**
     * 风险等级（low-低，medium-中，high-高）
     */
    private String riskLevel;
    
    /**
     * 预警标题
     */
    private String title;
    
    /**
     * 预警描述
     */
    private String description;
    
    /**
     * 触发值
     */
    private String triggerValue;
    
    /**
     * 阈值范围
     */
    private String thresholdRange;
    
    /**
     * 预警时间
     */
    private LocalDateTime alertTime;
    
    /**
     * 状态（0-待处理，1-处理中，2-已完成，3-已关闭）
     */
    private Integer status;
    
    /**
     * AI评估结果
     */
    private String aiAssessment;
    
    /**
     * AI建议
     */
    private String aiSuggestion;
    
    /**
     * 最后处理时间
     */
    private LocalDateTime lastHandleTime;
    
    /**
     * 关闭时间
     */
    private LocalDateTime closeTime;
    
    /**
     * 关闭原因
     */
    private String closeReason;

    /**
     * 预警来源（system-系统自动，grid_report-网格员上报）
     */
    private String alertSource;

    /**
     * 上报网格员ID（来源为 grid_report 时关联）
     */
    private Long reportWorkerId;

    /**
     * 老年人姓名（非数据库字段）
     */
    @TableField(exist = false)
    private String elderlyName;
}
