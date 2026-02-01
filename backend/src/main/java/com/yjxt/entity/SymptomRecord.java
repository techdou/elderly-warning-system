package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 症状记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("symptom_record")
public class SymptomRecord extends BaseEntity {
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 症状类型（头晕、胸闷、乏力等）
     */
    private String symptomType;
    
    /**
     * 症状描述
     */
    private String description;
    
    /**
     * 严重程度（1-轻微，2-中等，3-严重）
     */
    private Integer severity;
    
    /**
     * 发作时间
     */
    private LocalDateTime onsetTime;
    
    /**
     * 持续时间
     */
    private String duration;
    
    /**
     * 诱发因素
     */
    private String triggerFactor;
    
    /**
     * 缓解方式
     */
    private String reliefMethod;
    
    /**
     * 上报人ID
     */
    private Long reporterId;
    
    /**
     * 是否紧急上报（0-否，1-是）
     */
    private Integer isUrgent;
    
    /**
     * 备注
     */
    private String remark;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 老年人姓名（关联查询）
     */
    @TableField(exist = false)
    private String elderlyName;
    
    /**
     * 上报人姓名（关联查询）
     */
    @TableField(exist = false)
    private String reporterName;
}
