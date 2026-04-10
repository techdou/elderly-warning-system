package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.PaymentOrder;
import com.yjxt.entity.PaymentRecord;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 支付管理控制器
 */
@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * 分页查询支付订单列表
     */
    @GetMapping("/list")
    public Result<PageResult<PaymentOrder>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) Long payerId,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) Integer status) {
        Page<PaymentOrder> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<PaymentOrder> result = paymentService.getOrderPage(page, elderlyId, payerId, orderType, status);
        return Result.success(PageResult.of(result));
    }

    /**
     * 获取患者支付订单
     */
    @GetMapping("/patient/{elderlyId}")
    public Result<List<PaymentOrder>> getPatientOrders(@PathVariable Long elderlyId) {
        return Result.success(paymentService.getOrdersByElderlyId(elderlyId));
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    public Result<PaymentOrder> getById(@PathVariable Long id) {
        return Result.success(paymentService.getOrderDetailById(id));
    }

    /**
     * 创建支付订单
     */
    @PostMapping("/order")
    public Result<PaymentOrder> createOrder(@RequestBody PaymentOrder order) {
        if (order.getPayerId() == null) {
            order.setPayerId(SecurityUtils.getCurrentUserId());
        }
        PaymentOrder created = paymentService.createOrder(order);
        return Result.success(created);
    }

    /**
     * 支付订单（模拟）
     * data: { paymentMethod: 1-5, transNo: "xxx" }
     */
    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        Integer paymentMethod = (Integer) data.get("paymentMethod");
        String transNo = (String) data.get("transNo");
        // 未提供流水号时系统自动生成
        if (transNo == null || transNo.isEmpty()) {
            transNo = "TXN" + System.currentTimeMillis();
        }
        paymentService.payOrder(id, paymentMethod, transNo);
        return Result.success();
    }

    /**
     * 申请退款
     * data: { refundAmount: 100.00, reason: "xxx" }
     */
    @PostMapping("/{id}/refund")
    public Result<Void> refund(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        BigDecimal refundAmount = new BigDecimal(data.get("refundAmount").toString());
        String reason = (String) data.get("reason");
        paymentService.refundOrder(id, refundAmount, reason);
        return Result.success();
    }

    /**
     * 取消订单
     */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        String reason = (String) data.get("reason");
        paymentService.cancelOrder(id, reason);
        return Result.success();
    }

    /**
     * 查询订单流水
     */
    @GetMapping("/{id}/records")
    public Result<List<PaymentRecord>> getRecords(@PathVariable Long id) {
        return Result.success(paymentService.getRecordsByOrderId(id));
    }

    /**
     * 统计各类型订单金额
     */
    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> stats() {
        return Result.success(paymentService.statsByType());
    }
}
