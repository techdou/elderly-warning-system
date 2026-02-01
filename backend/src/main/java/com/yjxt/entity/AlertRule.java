package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 预警规则实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alert_rule")
public class AlertRule extends BaseEntity {
    
    /**
     * 规则名称
     */
    private String ruleName;
    
    /**
     * 关联慢性病类型ID
     */
    private Long diseaseTypeId;
    
    /**
     * 监测指标（blood_pressure_high, blood_sugar等）
     */
    private String indicator;
    
    /**
     * 比较运算符（gt, lt, gte, lte, eq, between）
     */
    private String operator;
    
    /**
     * 最小阈值
     */
    private BigDecimal thresholdMin;
    
    /**
     * 最大阈值
     */
    private BigDecimal thresholdMax;
    
    /**
     * 风险等级（low, medium, high）
     */
    private String riskLevel;
    
    /**
     * 预警消息模板
     */
    private String alertMessage;
    
    /**
     * 处理建议
     */
    private String suggestion;
    
    /**
     * 优先级
     */
    private Integer priority;
    
    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 疾病名称（关联查询）
     */
    @TableField(exist = false)
    private String diseaseName;
}
