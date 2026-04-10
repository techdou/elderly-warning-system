package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付订单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment_order")
public class PaymentOrder extends BaseEntity {

    /**
     * 订单编号（系统生成）
     */
    private String orderNo;

    /**
     * 患者(老年人)ID
     */
    private Long elderlyId;

    /**
     * 付款人用户ID（家属）
     */
    private Long payerId;

    /**
     * 订单类型（1-问诊费，2-处方药品费，3-上门服务费，4-随访服务费）
     */
    private Integer orderType;

    /**
     * 关联业务ID
     */
    private Long refId;

    /**
     * 关联业务编号
     */
    private String refNo;

    /**
     * 订单描述
     */
    private String description;

    /**
     * 订单金额（元）
     */
    private BigDecimal totalAmount;

    /**
     * 已支付金额（元）
     */
    private BigDecimal paidAmount;

    /**
     * 优惠金额（元）
     */
    private BigDecimal discountAmount;

    /**
     * 订单状态（0-待支付，1-已支付，2-已退款，3-已取消，4-部分退款）
     */
    private Integer status;

    /**
     * 订单过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 支付时间
     */
    private LocalDateTime payTime;

    /**
     * 退款时间
     */
    private LocalDateTime refundTime;

    /**
     * 退款金额（元）
     */
    private BigDecimal refundAmount;

    /**
     * 退款原因
     */
    private String refundReason;

    /**
     * 备注
     */
    private String remark;

    // ===== 非数据库字段 =====

    @TableField(exist = false)
    private String elderlyName;

    @TableField(exist = false)
    private String payerName;
}
