package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.MedicalOrder;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.MedicalOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 医嘱管理控制器
 */
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {
    
    private final MedicalOrderService medicalOrderService;
    
    /**
     * 获取医嘱列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<MedicalOrder>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) Integer status) {
        Page<MedicalOrder> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<MedicalOrder> result = medicalOrderService.getPage(page, elderlyId, doctorId, orderType, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取医嘱详情
     */
    @GetMapping("/{id}")
    public Result<MedicalOrder> getById(@PathVariable Long id) {
        MedicalOrder order = medicalOrderService.getById(id);
        return Result.success(order);
    }
    
    /**
     * 创建医嘱
     */
    @PostMapping
    public Result<Void> create(@RequestBody MedicalOrder order) {
        // 设置当前医生ID
        if (order.getDoctorId() == null) {
            order.setDoctorId(SecurityUtils.getCurrentUserId());
        }
        medicalOrderService.add(order);
        return Result.success();
    }
    
    /**
     * 更新医嘱
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody MedicalOrder order) {
        order.setId(id);
        medicalOrderService.update(order);
        return Result.success();
    }
    
    /**
     * 删除医嘱
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        medicalOrderService.delete(id);
        return Result.success();
    }
    
    /**
     * 更新医嘱状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        Integer status = (Integer) data.get("status");
        String reason = (String) data.get("reason");
        medicalOrderService.updateStatus(id, status, reason);
        return Result.success();
    }
    
    /**
     * 获取患者医嘱列表
     */
    @GetMapping("/patient/{elderlyId}")
    public Result<List<MedicalOrder>> getPatientOrders(@PathVariable Long elderlyId) {
        List<MedicalOrder> orders = medicalOrderService.getByElderlyId(elderlyId);
        return Result.success(orders);
    }
    
    /**
     * 获取患者有效医嘱列表
     */
    @GetMapping("/patient/{elderlyId}/active")
    public Result<List<MedicalOrder>> getPatientActiveOrders(@PathVariable Long elderlyId) {
        List<MedicalOrder> orders = medicalOrderService.getActiveByElderlyId(elderlyId);
        return Result.success(orders);
    }
}
