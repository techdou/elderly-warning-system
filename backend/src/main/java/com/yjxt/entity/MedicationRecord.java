package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 用药记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("medication_record")
public class MedicationRecord extends BaseEntity {
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 药品名称
     */
    private String medicineName;
    
    /**
     * 药品类型
     */
    private String medicineType;
    
    /**
     * 剂量
     */
    private String dosage;
    
    /**
     * 服用频次（如：每日3次）
     */
    private String frequency;
    
    /**
     * 用法（如：饭后服用）
     */
    private String usageMethod;
    
    /**
     * 开始日期
     */
    private LocalDate startDate;
    
    /**
     * 结束日期
     */
    private LocalDate endDate;
    
    /**
     * 开药医生
     */
    private String prescriber;
    
    /**
     * 开药医院
     */
    private String hospital;
    
    /**
     * 状态（0-停用，1-使用中）
     */
    private Integer status;
    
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
}
