package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 网格员上报记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("grid_report")
public class GridReport extends BaseEntity {
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 上报网格员ID
     */
    private Long reportWorkerId;
    
    /**
     * 上报类型（disease-病情上报，referral-转诊申请，urgent-紧急求助）
     */
    private String reportType;
    
    /**
     * 疾病类别（mental-精神类，chronic-慢性病类，other-其他）
     */
    private String diseaseCategory;
    
    /**
     * 上报内容
     */
    private String reportContent;
    
    /**
     * 紧急程度（1-普通，2-紧急，3-特急）
     */
    private Integer urgencyLevel;
    
    /**
     * 状态（0-待处理，1-处理中，2-已完成，3-已拒绝）
     */
    private Integer status;
    
    /**
     * 处理人ID（社区管理员）
     */
    private Long handlerId;
    
    /**
     * 处理结果
     */
    private String handleResult;
    
    /**
     * 处理时间
     */
    private LocalDateTime handleTime;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 老年人姓名（关联查询）
     */
    @TableField(exist = false)
    private String elderlyName;
    
    /**
     * 上报网格员姓名（关联查询）
     */
    @TableField(exist = false)
    private String reportWorkerName;
    
    /**
     * 处理人姓名（关联查询）
     */
    @TableField(exist = false)
    private String handlerName;
}
