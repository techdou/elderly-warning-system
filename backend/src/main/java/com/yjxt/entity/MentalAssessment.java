package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 精神状态评估实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mental_assessment")
public class MentalAssessment extends BaseEntity {

    private Long elderlyId;

    private Long assessorId;

    /**
     * 情绪稳定性评分（1-5）
     */
    private Integer emotionStability;

    /**
     * 睡眠质量评分（1-5）
     */
    private Integer sleepQuality;

    /**
     * 冲动行为评分（1-5）
     */
    private Integer impulseBehavior;

    /**
     * 定向力/认知评分（1-5）
     */
    private Integer cognitiveStatus;

    /**
     * 精神风险等级（low/medium/high/urgent）
     */
    private String mentalRiskLevel;

    /**
     * 评估时间
     */
    private LocalDateTime assessmentTime;

    private String remark;

    // ---- 非数据库字段，用于前端显示 ----
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String elderlyName;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String assessorName;
}
