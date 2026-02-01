package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.HealthRecord;
import com.yjxt.entity.MedicationRecord;
import com.yjxt.entity.SymptomRecord;

import java.util.List;
import java.util.Map;

/**
 * 健康服务接口
 */
public interface HealthService {
    
    // ========== 健康记录相关 ==========
    
    /**
     * 获取健康记录分页列表
     */
    Page<HealthRecord> getHealthRecordPage(Page<HealthRecord> page, Long elderlyId, Integer dataSource);
    
    /**
     * 获取健康记录详情
     */
    HealthRecord getHealthRecordById(Long id);
    
    /**
     * 新增健康记录
     */
    void addHealthRecord(HealthRecord record);
    
    /**
     * 修改健康记录
     */
    void updateHealthRecord(HealthRecord record);
    
    /**
     * 删除健康记录
     */
    void deleteHealthRecord(Long id);
    
    /**
     * 获取老年人最新健康数据
     */
    HealthRecord getLatestHealthRecord(Long elderlyId);
    
    /**
     * 获取健康趋势数据
     */
    Map<String, Object> getHealthTrend(Long elderlyId, Integer days);
    
    // ========== 用药记录相关 ==========
    
    /**
     * 获取用药记录分页列表
     */
    Page<MedicationRecord> getMedicationPage(Page<MedicationRecord> page, Long elderlyId, Integer status);
    
    /**
     * 获取用药记录详情
     */
    MedicationRecord getMedicationById(Long id);
    
    /**
     * 新增用药记录
     */
    void addMedication(MedicationRecord record);
    
    /**
     * 修改用药记录
     */
    void updateMedication(MedicationRecord record);
    
    /**
     * 删除用药记录
     */
    void deleteMedication(Long id);
    
    /**
     * 获取老年人当前使用中的用药列表
     */
    List<MedicationRecord> getActiveMedications(Long elderlyId);
    
    // ========== 症状记录相关 ==========
    
    /**
     * 获取症状记录分页列表
     */
    Page<SymptomRecord> getSymptomPage(Page<SymptomRecord> page, Long elderlyId, String symptomType);
    
    /**
     * 获取症状记录详情
     */
    SymptomRecord getSymptomById(Long id);
    
    /**
     * 新增症状记录
     */
    void addSymptom(SymptomRecord record);
    
    /**
     * 修改症状记录
     */
    void updateSymptom(SymptomRecord record);
    
    /**
     * 删除症状记录
     */
    void deleteSymptom(Long id);
    
    /**
     * 获取老年人最近的症状记录
     */
    List<SymptomRecord> getRecentSymptoms(Long elderlyId, Integer days);
}
