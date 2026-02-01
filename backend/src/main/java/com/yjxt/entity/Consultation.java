package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 问诊实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("consultation")
public class Consultation extends BaseEntity {
    
    /**
     * 老年人ID（患者ID）
     */
    private Long elderlyId;
    
    /**
     * 家属ID（发起人）
     */
    private Long familyId;
    
    /**
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 问诊类型（1-图文问诊，2-视频问诊，3-电话问诊）
     */
    private Integer consultationType;
    
    /**
     * 主诉/问题描述
     */
    private String chiefComplaint;
    
    /**
     * 症状描述
     */
    private String symptoms;
    
    /**
     * 附件图片（JSON数组）
     */
    private String images;
    
    /**
     * 状态（0-待接诊，1-进行中，2-已完成，3-已取消）
     */
    private Integer status;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 诊断结论
     */
    private String diagnosis;
    
    /**
     * 处理建议
     */
    private String suggestion;
    
    /**
     * 处方信息
     */
    private String prescription;
    
    /**
     * 取消原因
     */
    private String cancelReason;
    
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
     * 家属姓名（关联查询）
     */
    @TableField(exist = false)
    private String familyName;
    
    /**
     * 医生姓名（关联查询）
     */
    @TableField(exist = false)
    private String doctorName;
    
    /**
     * 老年人出生日期（关联查询，用于计算年龄）
     */
    @TableField(exist = false)
    private java.time.LocalDate elderlyBirthDate;
}
