package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 老人重点标签实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("elderly_tag")
public class ElderlyTag extends BaseEntity {

    /**
     * 老人ID
     */
    private Long elderlyId;

    /**
     * 标签编码（mental_disorder/disabled/living_alone/cognitive_impairment）
     */
    private String tagCode;

    /**
     * 标签名称
     */
    private String tagName;

    /**
     * 状态（0-停用，1-启用）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
