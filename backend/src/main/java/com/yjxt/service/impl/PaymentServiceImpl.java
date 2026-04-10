package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.PaymentOrder;
import com.yjxt.entity.PaymentRecord;
import com.yjxt.mapper.PaymentOrderMapper;
import com.yjxt.mapper.PaymentRecordMapper;
import com.yjxt.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 支付管理 Service 实现
 */
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentOrderMapper paymentOrderMapper;
    private final PaymentRecordMapper paymentRecordMapper;

    @Override
    public Page<PaymentOrder> getOrderPage(Page<PaymentOrder> page, Long elderlyId, Long payerId,
                                           Integer orderType, Integer status) {
        return paymentOrderMapper.selectPageWithDetail(page, elderlyId, payerId, orderType, status);
    }

    @Override
    public List<PaymentOrder> getOrdersByElderlyId(Long elderlyId) {
        return paymentOrderMapper.selectByElderlyId(elderlyId);
    }

    @Override
    public PaymentOrder getOrderDetailById(Long id) {
        return paymentOrderMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentOrder createOrder(PaymentOrder order) {
        // 生成订单编号：PAY + 年月日时分秒 + 4位随机数
        String orderNo = "PAY" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) +
                String.format("%04d", ThreadLocalRandom.current().nextInt(9999));
        order.setOrderNo(orderNo);

        if (order.getStatus() == null) {
            order.setStatus(0); // 待支付
        }
        if (order.getPaidAmount() == null) {
            order.setPaidAmount(BigDecimal.ZERO);
        }
        if (order.getDiscountAmount() == null) {
            order.setDiscountAmount(BigDecimal.ZERO);
        }
        if (order.getRefundAmount() == null) {
            order.setRefundAmount(BigDecimal.ZERO);
        }
        // 默认过期时间：24小时后
        if (order.getExpireTime() == null) {
            order.setExpireTime(LocalDateTime.now().plusHours(24));
        }

        paymentOrderMapper.insert(order);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long orderId, Integer paymentMethod, String transNo) {
        PaymentOrder order = paymentOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常，无法支付");
        }
        if (order.getExpireTime() != null && LocalDateTime.now().isAfter(order.getExpireTime())) {
            // 过期自动取消
            order.setStatus(3);
            paymentOrderMapper.updateById(order);
            throw new RuntimeException("订单已过期，请重新创建订单");
        }

        // 更新订单状态
        order.setStatus(1); // 已支付
        order.setPaidAmount(order.getTotalAmount().subtract(order.getDiscountAmount()));
        order.setPayTime(LocalDateTime.now());
        paymentOrderMapper.updateById(order);

        // 生成支付流水
        PaymentRecord record = new PaymentRecord();
        record.setPaymentOrderId(orderId);
        record.setOrderNo(order.getOrderNo());
        record.setTransNo(transNo);
        record.setPaymentMethod(paymentMethod);
        record.setPaymentType(1); // 支付
        record.setAmount(order.getPaidAmount());
        record.setStatus(1); // 成功
        paymentRecordMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundOrder(Long orderId, BigDecimal refundAmount, String reason) {
        PaymentOrder order = paymentOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("仅已支付的订单可以退款");
        }

        BigDecimal maxRefund = order.getPaidAmount().subtract(order.getRefundAmount());
        if (refundAmount.compareTo(maxRefund) > 0) {
            throw new RuntimeException("退款金额超过可退金额：" + maxRefund);
        }

        BigDecimal newRefunded = order.getRefundAmount().add(refundAmount);
        order.setRefundAmount(newRefunded);
        order.setRefundReason(reason);
        order.setRefundTime(LocalDateTime.now());

        // 判断是全额退款还是部分退款
        if (newRefunded.compareTo(order.getPaidAmount()) >= 0) {
            order.setStatus(2); // 已退款
        } else {
            order.setStatus(4); // 部分退款
        }
        paymentOrderMapper.updateById(order);

        // 生成退款流水
        PaymentRecord record = new PaymentRecord();
        record.setPaymentOrderId(orderId);
        record.setOrderNo(order.getOrderNo());
        record.setPaymentMethod(5); // 其他（退款）
        record.setPaymentType(2); // 退款
        record.setAmount(refundAmount);
        record.setStatus(1); // 成功
        record.setRemark(reason);
        paymentRecordMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, String reason) {
        PaymentOrder order = paymentOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("仅待支付状态的订单可以取消");
        }
        order.setStatus(3); // 已取消
        order.setRemark((order.getRemark() == null ? "" : order.getRemark() + "；") + "取消原因：" + reason);
        paymentOrderMapper.updateById(order);
    }

    @Override
    public List<PaymentRecord> getRecordsByOrderId(Long orderId) {
        return paymentRecordMapper.selectByOrderId(orderId);
    }

    @Override
    public List<Map<String, Object>> statsByType() {
        // 简单统计各类型订单金额汇总
        return paymentOrderMapper.selectMaps(
                new LambdaQueryWrapper<PaymentOrder>()
                        .select(PaymentOrder::getOrderType)
                        .eq(PaymentOrder::getDeleted, 0)
                        .groupBy(PaymentOrder::getOrderType)
        );
    }
}
