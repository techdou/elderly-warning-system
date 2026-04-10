package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.DrugPrescription;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.DrugPrescriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 处方管理控制器
 */
@RestController
@RequestMapping("/prescription")
@RequiredArgsConstructor
public class DrugPrescriptionController {

    private final DrugPrescriptionService prescriptionService;

    /**
     * 分页查询处方列表
     */
    @GetMapping("/list")
    public Result<PageResult<DrugPrescription>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Integer status) {
        Page<DrugPrescription> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<DrugPrescription> result = prescriptionService.getPage(page, elderlyId, doctorId, status);
        return Result.success(PageResult.of(result));
    }

    /**
     * 获取患者处方列表
     */
    @GetMapping("/patient/{elderlyId}")
    public Result<List<DrugPrescription>> getPatientPrescriptions(@PathVariable Long elderlyId) {
        return Result.success(prescriptionService.getByElderlyId(elderlyId));
    }

    /**
     * 获取处方详情（含药品明细）
     */
    @GetMapping("/{id}")
    public Result<DrugPrescription> getDetail(@PathVariable Long id) {
        return Result.success(prescriptionService.getDetailById(id));
    }

    /**
     * 开具处方（含药品明细）
     */
    @PostMapping
    public Result<Void> create(@RequestBody DrugPrescription prescription) {
        // 设置当前医生ID
        if (prescription.getDoctorId() == null) {
            prescription.setDoctorId(SecurityUtils.getCurrentUserId());
        }
        prescriptionService.createPrescription(prescription);
        return Result.success();
    }

    /**
     * 确认取药
     */
    @PutMapping("/{id}/pickup")
    public Result<Void> confirmPickup(@PathVariable Long id) {
        prescriptionService.confirmPickup(id);
        return Result.success();
    }

    /**
     * 作废处方
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        String reason = (String) data.get("reason");
        prescriptionService.cancelPrescription(id, reason);
        return Result.success();
    }
}
