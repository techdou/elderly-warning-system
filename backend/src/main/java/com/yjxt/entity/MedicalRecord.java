package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

/**
 * 诊疗记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("medical_record")
@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicalRecord extends BaseEntity {
    
    /**
     * 老年人ID（患者ID）
     */
    @JsonAlias("patientId")
    private Long elderlyId;
    
    /**
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 诊疗类型（1-门诊，2-复诊，3-会诊，4-远程诊疗，5-上门诊疗）
     */
    @JsonAlias("type")
    private Integer recordType;
    
    /**
     * 就诊时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime visitTime;
    
    /**
     * 主诉
     */
    private String chiefComplaint;
    
    /**
     * 现病史
     */
    private String presentIllness;
    
    /**
     * 既往病史
     */
    private String pastHistory;
    
    /**
     * 体格检查
     */
    private String physicalExam;
    
    /**
     * 辅助检查
     */
    private String auxiliaryExam;
    
    /**
     * 诊断结果
     */
    private String diagnosis;
    
    /**
     * 诊断编码（ICD-10）
     */
    private String diagnosisCode;
    
    /**
     * 治疗方案
     */
    private String treatmentPlan;
    
    /**
     * 处方信息（JSON格式）
     */
    private String prescription;
    
    /**
     * 医嘱
     */
    @JsonAlias("advice")
    private String doctorAdvice;
    
    /**
     * 随访建议
     */
    private String followupAdvice;
    
    /**
     * 下次复诊时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime nextVisitTime;
    
    /**
     * 附件（JSON数组，检查报告等）
     */
    private String attachments;
    
    /**
     * 状态（0-草稿，1-已提交，2-已审核）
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
    
    /**
     * 医生姓名（关联查询）
     */
    @TableField(exist = false)
    private String doctorName;
}
