package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 健康记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("health_record")
public class HealthRecord extends BaseEntity {
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 收缩压（mmHg）
     */
    private Integer bloodPressureHigh;
    
    /**
     * 舒张压（mmHg）
     */
    private Integer bloodPressureLow;
    
    /**
     * 血糖（mmol/L）
     */
    private BigDecimal bloodSugar;
    
    /**
     * 血糖类型（1-空腹，2-餐后）
     */
    private Integer bloodSugarType;
    
    /**
     * 心率（次/分）
     */
    private Integer heartRate;
    
    /**
     * 体温（℃）
     */
    private BigDecimal temperature;
    
    /**
     * 血氧饱和度（%）
     */
    private Integer bloodOxygen;
    
    /**
     * 体重（kg）
     */
    private BigDecimal weight;
    
    /**
     * 身高（cm）
     */
    private BigDecimal height;
    
    /**
     * BMI
     */
    private BigDecimal bmi;
    
    /**
     * 记录时间
     */
    private LocalDateTime recordTime;
    
    /**
     * 数据来源（1-家属填报，2-随访采集，3-设备上传）
     */
    private Integer dataSource;
    
    /**
     * 填报人ID
     */
    private Long recorderId;
    
    /**
     * 备注
     */
    private String remark;
}
