package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 处方药品明细实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "drug_prescription_item", excludeProperty = {"createBy", "updateBy"})
public class DrugPrescriptionItem extends BaseEntity {

    /**
     * 处方单ID
     */
    private Long prescriptionId;

    /**
     * 药品ID
     */
    private Long drugId;

    /**
     * 药品名称（冗余存储）
     */
    private String drugName;

    /**
     * 规格
     */
    private String specification;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 单位
     */
    private String unit;

    /**
     * 剂量（每次用量）
     */
    private String dosage;

    /**
     * 频次（如：每日3次）
     */
    private String frequency;

    /**
     * 用法（如：饭后口服）
     */
    private String usageMethod;

    /**
     * 单价（元）
     */
    private BigDecimal unitPrice;

    /**
     * 小计金额（元）
     */
    private BigDecimal subtotal;

    /**
     * 备注
     */
    private String remark;
}
