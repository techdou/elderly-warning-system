package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.HealthRecord;
import com.yjxt.entity.MedicationRecord;
import com.yjxt.entity.SymptomRecord;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 健康数据控制器
 */
@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
public class HealthController {
    
    private final HealthService healthService;
    
    // ========== 健康记录相关 ==========
    
    /**
     * 获取健康记录列表（分页）
     */
    @GetMapping("/record/list")
    public Result<PageResult<HealthRecord>> recordList(
            PageQuery pageQuery,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) Integer dataSource) {
        Page<HealthRecord> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<HealthRecord> result = healthService.getHealthRecordPage(page, elderlyId, dataSource);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取健康记录详情
     */
    @GetMapping("/record/{id}")
    public Result<HealthRecord> getRecordById(@PathVariable Long id) {
        HealthRecord record = healthService.getHealthRecordById(id);
        return Result.success(record);
    }
    
    /**
     * 新增健康记录
     */
    @PostMapping("/record")
    public Result<Void> addRecord(@RequestBody HealthRecord record) {
        record.setRecorderId(SecurityUtils.getCurrentUserId());
        if (record.getDataSource() == null) {
            record.setDataSource(1); // 家属填报
        }
        healthService.addHealthRecord(record);
        return Result.success();
    }
    
    /**
     * 修改健康记录
     */
    @PutMapping("/record/{id}")
    public Result<Void> updateRecord(@PathVariable Long id, @RequestBody HealthRecord record) {
        record.setId(id);
        healthService.updateHealthRecord(record);
        return Result.success();
    }
    
    /**
     * 删除健康记录
     */
    @DeleteMapping("/record/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        healthService.deleteHealthRecord(id);
        return Result.success();
    }
    
    /**
     * 获取老年人最新健康数据
     */
    @GetMapping("/latest/{elderlyId}")
    public Result<HealthRecord> getLatest(@PathVariable Long elderlyId) {
        HealthRecord record = healthService.getLatestHealthRecord(elderlyId);
        return Result.success(record);
    }
    
    /**
     * 获取健康趋势数据
     */
    @GetMapping("/trend/{elderlyId}")
    public Result<Map<String, Object>> getTrend(
            @PathVariable Long elderlyId,
            @RequestParam(defaultValue = "7") Integer days) {
        Map<String, Object> trend = healthService.getHealthTrend(elderlyId, days);
        return Result.success(trend);
    }
    
    // ========== 用药记录相关 ==========
    
    /**
     * 获取用药记录列表
     */
    @GetMapping("/medication/list")
    public Result<PageResult<MedicationRecord>> medicationList(
            PageQuery pageQuery,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) Integer status) {
        Page<MedicationRecord> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<MedicationRecord> result = healthService.getMedicationPage(page, elderlyId, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取用药记录详情
     */
    @GetMapping("/medication/{id}")
    public Result<MedicationRecord> getMedicationById(@PathVariable Long id) {
        MedicationRecord record = healthService.getMedicationById(id);
        return Result.success(record);
    }
    
    /**
     * 新增用药记录
     */
    @PostMapping("/medication")
    public Result<Void> addMedication(@RequestBody MedicationRecord record) {
        healthService.addMedication(record);
        return Result.success();
    }
    
    /**
     * 修改用药记录
     */
    @PutMapping("/medication/{id}")
    public Result<Void> updateMedication(@PathVariable Long id, @RequestBody MedicationRecord record) {
        record.setId(id);
        healthService.updateMedication(record);
        return Result.success();
    }
    
    /**
     * 删除用药记录
     */
    @DeleteMapping("/medication/{id}")
    public Result<Void> deleteMedication(@PathVariable Long id) {
        healthService.deleteMedication(id);
        return Result.success();
    }
    
    /**
     * 获取老年人当前使用中的用药列表
     */
    @GetMapping("/medication/active/{elderlyId}")
    public Result<List<MedicationRecord>> getActiveMedications(@PathVariable Long elderlyId) {
        List<MedicationRecord> medications = healthService.getActiveMedications(elderlyId);
        return Result.success(medications);
    }
    
    // ========== 症状记录相关 ==========
    
    /**
     * 获取症状记录列表
     */
    @GetMapping("/symptom/list")
    public Result<PageResult<SymptomRecord>> symptomList(
            PageQuery pageQuery,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) String symptomType) {
        Page<SymptomRecord> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<SymptomRecord> result = healthService.getSymptomPage(page, elderlyId, symptomType);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取症状记录详情
     */
    @GetMapping("/symptom/{id}")
    public Result<SymptomRecord> getSymptomById(@PathVariable Long id) {
        SymptomRecord record = healthService.getSymptomById(id);
        return Result.success(record);
    }
    
    /**
     * 新增症状记录
     */
    @PostMapping("/symptom")
    public Result<Void> addSymptom(@RequestBody SymptomRecord record) {
        record.setReporterId(SecurityUtils.getCurrentUserId());
        healthService.addSymptom(record);
        return Result.success();
    }
    
    /**
     * 修改症状记录
     */
    @PutMapping("/symptom/{id}")
    public Result<Void> updateSymptom(@PathVariable Long id, @RequestBody SymptomRecord record) {
        record.setId(id);
        healthService.updateSymptom(record);
        return Result.success();
    }
    
    /**
     * 删除症状记录
     */
    @DeleteMapping("/symptom/{id}")
    public Result<Void> deleteSymptom(@PathVariable Long id) {
        healthService.deleteSymptom(id);
        return Result.success();
    }
    
    /**
     * 获取老年人最近的症状记录
     */
    @GetMapping("/symptom/recent/{elderlyId}")
    public Result<List<SymptomRecord>> getRecentSymptoms(
            @PathVariable Long elderlyId,
            @RequestParam(defaultValue = "7") Integer days) {
        List<SymptomRecord> symptoms = healthService.getRecentSymptoms(elderlyId, days);
        return Result.success(symptoms);
    }
}
