package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 老年人慢性病关联实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("elderly_chronic_disease")
public class ElderlyChronicDisease extends BaseEntity {
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 慢性病类型ID
     */
    private Long diseaseTypeId;
    
    /**
     * 确诊日期
     */
    private LocalDate diagnosisDate;
    
    /**
     * 确诊医院
     */
    private String diagnosisHospital;
    
    /**
     * 严重程度（1-轻度，2-中度，3-重度）
     */
    private Integer severity;
    
    /**
     * 当前状态（1-稳定，2-控制中，3-恶化）
     */
    private Integer currentStatus;
    
    /**
     * 治疗方案
     */
    private String treatmentPlan;
    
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
     * 疾病名称（关联查询）
     */
    @TableField(exist = false)
    private String diseaseName;
    
    /**
     * 疾病编码（关联查询）
     */
    @TableField(exist = false)
    private String diseaseCode;
}
