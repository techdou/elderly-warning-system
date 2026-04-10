package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 精神异常事件上报实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mental_incident_report")
public class MentalIncidentReport extends BaseEntity {

    private Long elderlyId;

    private Long reporterId;

    /**
     * 异常类型（aggressive/hallucination/delusion/lost_contact/other）
     */
    private String incidentType;

    /**
     * 严重级别（low/medium/high/urgent）
     */
    private String severityLevel;

    /**
     * 是否紧急（0-否，1-是）
     */
    private Integer urgent;

    /**
     * 发生时间
     */
    private LocalDateTime incidentTime;

    /**
     * 事件描述
     */
    private String description;

    /**
     * 处置状态（0-待处理，1-处理中，2-已处理）
     */
    private Integer status;

    /** 处理人ID */
    private Long handlerId;

    /** 处理备注 */
    private String handleRemark;

    /** 处理完成时间 */
    private LocalDateTime handleTime;

    private String remark;

    // ---- DB无对应字段，用于前端显示 ----
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String elderlyName;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String reporterName;
}
