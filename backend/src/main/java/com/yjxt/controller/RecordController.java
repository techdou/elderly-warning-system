package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.MedicalRecord;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.MedicalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 诊疗记录控制器
 */
@RestController
@RequestMapping("/medical-record")
@RequiredArgsConstructor
public class RecordController {
    
    private final MedicalRecordService medicalRecordService;
    
    /**
     * 获取诊疗记录列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<MedicalRecord>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Integer recordType,
            @RequestParam(required = false) Integer status) {
        Page<MedicalRecord> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<MedicalRecord> result = medicalRecordService.getPage(page, elderlyId, doctorId, recordType, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取诊疗记录详情
     */
    @GetMapping("/{id}")
    public Result<MedicalRecord> getById(@PathVariable Long id) {
        MedicalRecord record = medicalRecordService.getById(id);
        return Result.success(record);
    }
    
    /**
     * 创建诊疗记录
     */
    @PostMapping
    public Result<Void> create(@RequestBody MedicalRecord record) {
        // 设置当前医生ID
        if (record.getDoctorId() == null) {
            record.setDoctorId(SecurityUtils.getCurrentUserId());
        }
        medicalRecordService.add(record);
        return Result.success();
    }
    
    /**
     * 更新诊疗记录
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody MedicalRecord record) {
        record.setId(id);
        medicalRecordService.update(record);
        return Result.success();
    }
    
    /**
     * 删除诊疗记录
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        medicalRecordService.delete(id);
        return Result.success();
    }
    
    /**
     * 获取患者诊疗记录列表
     */
    @GetMapping("/patient/{elderlyId}")
    public Result<List<MedicalRecord>> getPatientRecords(@PathVariable Long elderlyId) {
        List<MedicalRecord> records = medicalRecordService.getByElderlyId(elderlyId);
        return Result.success(records);
    }
}
