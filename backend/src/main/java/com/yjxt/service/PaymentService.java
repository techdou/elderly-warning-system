package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.PaymentOrder;
import com.yjxt.entity.PaymentRecord;

import java.math.BigDecimal;
import java.util.List;

/**
 * 支付管理 Service
 */
public interface PaymentService {

    /** 分页查询支付订单 */
    Page<PaymentOrder> getOrderPage(Page<PaymentOrder> page, Long elderlyId, Long payerId, Integer orderType, Integer status);

    /** 获取患者订单列表 */
    List<PaymentOrder> getOrdersByElderlyId(Long elderlyId);

    /** 根据ID查询订单详情（含流水） */
    PaymentOrder getOrderDetailById(Long id);

    /** 创建支付订单 */
    PaymentOrder createOrder(PaymentOrder order);

    /** 支付订单（生成支付流水） */
    void payOrder(Long orderId, Integer paymentMethod, String transNo);

    /** 申请退款 */
    void refundOrder(Long orderId, BigDecimal refundAmount, String reason);

    /** 取消订单 */
    void cancelOrder(Long orderId, String reason);

    /** 查询订单流水记录 */
    List<PaymentRecord> getRecordsByOrderId(Long orderId);

    /** 统计各类型订单金额（用于统计页） */
    List<java.util.Map<String, Object>> statsByType();
}
