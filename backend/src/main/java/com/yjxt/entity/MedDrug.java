package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 药品信息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("med_drug")
public class MedDrug extends BaseEntity {

    /**
     * 药品编码
     */
    private String drugCode;

    /**
     * 药品名称
     */
    private String drugName;

    /**
     * 药品别名/通用名
     */
    private String drugAlias;

    /**
     * 药品分类（降压药/降糖药/心血管/精神类/其他）
     */
    private String drugCategory;

    /**
     * 规格（如：5mg/片）
     */
    private String specification;

    /**
     * 单位（片/粒/支/瓶等）
     */
    private String unit;

    /**
     * 生产厂家
     */
    private String manufacturer;

    /**
     * 批准文号
     */
    private String approvalNo;

    /**
     * 单价（元）
     */
    private BigDecimal price;

    /**
     * 库存数量
     */
    private Integer stockQty;

    /**
     * 库存预警数量
     */
    private Integer stockWarning;

    /**
     * 存储条件
     */
    private String storageCondition;

    /**
     * 药品说明
     */
    private String description;

    /**
     * 状态（0-下架，1-在售）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
