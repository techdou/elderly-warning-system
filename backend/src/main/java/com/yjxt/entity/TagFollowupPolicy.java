package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 标签随访策略实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tag_followup_policy")
public class TagFollowupPolicy extends BaseEntity {

    /**
     * 标签编码
     */
    private String tagCode;

    /**
     * 标签名称
     */
    private String tagName;

    /**
     * 随访间隔（天）
     */
    private Integer followupIntervalDays;

    /**
     * 风险阈值（0-100）
     */
    private Integer riskThreshold;

    /**
     * 预警风险等级（low/medium/high/urgent）
     */
    private String alertRiskLevel;

    /**
     * 状态（0-停用，1-启用）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
