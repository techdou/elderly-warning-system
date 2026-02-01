package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 医嘱实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("medical_order")
public class MedicalOrder extends BaseEntity {
    
    /**
     * 老年人ID（患者ID）
     */
    private Long elderlyId;
    
    /**
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 关联诊疗记录ID
     */
    private Long recordId;
    
    /**
     * 医嘱类型（1-长期医嘱，2-临时医嘱，3-出院医嘱）
     */
    private Integer orderType;
    
    /**
     * 医嘱内容
     */
    private String content;
    
    /**
     * 用药名称
     */
    private String medicineName;
    
    /**
     * 剂量
     */
    private String dosage;
    
    /**
     * 频次（每日几次）
     */
    private String frequency;
    
    /**
     * 用法
     */
    @TableField("`usage`")  // usage 是 MySQL 保留关键字，需要用反引号包裹
    private String usage;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 状态（0-已开立，1-执行中，2-已停止，3-已完成）
     */
    private Integer status;
    
    /**
     * 执行说明
     */
    private String executeNote;
    
    /**
     * 停止原因
     */
    private String stopReason;
    
    /**
     * 停止时间
     */
    private LocalDateTime stopTime;
    
    /**
     * 建议随访频率（如：每周1次、每月2次）
     */
    private String followupFrequency;
    
    /**
     * 随访频率调整原因
     */
    private String frequencyAdjustReason;
    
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
     * 医生姓名（关联查询）
     */
    @TableField(exist = false)
    private String doctorName;
}
