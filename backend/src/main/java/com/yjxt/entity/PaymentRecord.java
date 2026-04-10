package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 支付流水实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment_record")
public class PaymentRecord extends BaseEntity {

    /**
     * 支付订单ID
     */
    private Long paymentOrderId;

    /**
     * 关联订单编号
     */
    private String orderNo;

    /**
     * 第三方交易流水号
     */
    private String transNo;

    /**
     * 支付方式（1-微信支付，2-支付宝，3-现金，4-医保，5-其他）
     */
    private Integer paymentMethod;

    /**
     * 流水类型（1-支付，2-退款）
     */
    private Integer paymentType;

    /**
     * 流水金额（元）
     */
    private BigDecimal amount;

    /**
     * 状态（1-成功，2-失败，3-处理中）
     */
    private Integer status;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 操作员ID
     */
    private Long operatorId;

    /**
     * 备注
     */
    private String remark;
}
