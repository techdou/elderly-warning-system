package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.HealthRecord;
import com.yjxt.entity.MedicationRecord;
import com.yjxt.entity.SymptomRecord;
import com.yjxt.mapper.HealthRecordMapper;
import com.yjxt.mapper.MedicationRecordMapper;
import com.yjxt.mapper.SymptomRecordMapper;
import com.yjxt.service.AlertTriggerService;
import com.yjxt.service.HealthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 健康服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthServiceImpl implements HealthService {
    
    private final HealthRecordMapper healthRecordMapper;
    private final MedicationRecordMapper medicationRecordMapper;
    private final SymptomRecordMapper symptomRecordMapper;
    private final AlertTriggerService alertTriggerService;
    
    // ========== 健康记录相关 ==========
    
    @Override
    public Page<HealthRecord> getHealthRecordPage(Page<HealthRecord> page, Long elderlyId, Integer dataSource) {
        LambdaQueryWrapper<HealthRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(elderlyId != null, HealthRecord::getElderlyId, elderlyId)
               .eq(dataSource != null, HealthRecord::getDataSource, dataSource)
               .orderByDesc(HealthRecord::getRecordTime);
        return healthRecordMapper.selectPage(page, wrapper);
    }
    
    @Override
    public HealthRecord getHealthRecordById(Long id) {
        return healthRecordMapper.selectById(id);
    }
    
    @Override
    public void addHealthRecord(HealthRecord record) {
        if (record.getRecordTime() == null) {
            record.setRecordTime(LocalDateTime.now());
        }
        // 计算BMI
        if (record.getWeight() != null && record.getHeight() != null && record.getHeight().doubleValue() > 0) {
            double heightM = record.getHeight().doubleValue() / 100;
            double bmi = record.getWeight().doubleValue() / (heightM * heightM);
            record.setBmi(java.math.BigDecimal.valueOf(Math.round(bmi * 10) / 10.0));
        }
        healthRecordMapper.insert(record);
        
        // 检查并触发预警
        try {
            alertTriggerService.checkAndTriggerAlert(record);
        } catch (Exception e) {
            log.error("预警检查失败: elderlyId={}, error={}", record.getElderlyId(), e.getMessage(), e);
        }
    }
    
    @Override
    public void updateHealthRecord(HealthRecord record) {
        // 重新计算BMI
        if (record.getWeight() != null && record.getHeight() != null && record.getHeight().doubleValue() > 0) {
            double heightM = record.getHeight().doubleValue() / 100;
            double bmi = record.getWeight().doubleValue() / (heightM * heightM);
            record.setBmi(java.math.BigDecimal.valueOf(Math.round(bmi * 10) / 10.0));
        }
        healthRecordMapper.updateById(record);
    }
    
    @Override
    public void deleteHealthRecord(Long id) {
        healthRecordMapper.deleteById(id);
    }
    
    @Override
    public HealthRecord getLatestHealthRecord(Long elderlyId) {
        return healthRecordMapper.selectLatestByElderlyId(elderlyId);
    }
    
    @Override
    public Map<String, Object> getHealthTrend(Long elderlyId, Integer days) {
        List<HealthRecord> records = healthRecordMapper.selectByElderlyIdAndDays(elderlyId, days);
        
        Map<String, Object> trend = new HashMap<>();
        trend.put("records", records);
        
        // 提取各项指标的趋势数据
        trend.put("bloodPressureHigh", records.stream()
                .filter(r -> r.getBloodPressureHigh() != null)
                .map(r -> Map.of("time", r.getRecordTime(), "value", r.getBloodPressureHigh()))
                .collect(Collectors.toList()));
        
        trend.put("bloodPressureLow", records.stream()
                .filter(r -> r.getBloodPressureLow() != null)
                .map(r -> Map.of("time", r.getRecordTime(), "value", r.getBloodPressureLow()))
                .collect(Collectors.toList()));
        
        trend.put("bloodSugar", records.stream()
                .filter(r -> r.getBloodSugar() != null)
                .map(r -> Map.of("time", r.getRecordTime(), "value", r.getBloodSugar()))
                .collect(Collectors.toList()));
        
        trend.put("heartRate", records.stream()
                .filter(r -> r.getHeartRate() != null)
                .map(r -> Map.of("time", r.getRecordTime(), "value", r.getHeartRate()))
                .collect(Collectors.toList()));
        
        return trend;
    }
    
    // ========== 用药记录相关 ==========
    
    @Override
    public Page<MedicationRecord> getMedicationPage(Page<MedicationRecord> page, Long elderlyId, Integer status) {
        LambdaQueryWrapper<MedicationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(elderlyId != null, MedicationRecord::getElderlyId, elderlyId)
               .eq(status != null, MedicationRecord::getStatus, status)
               .orderByDesc(MedicationRecord::getCreateTime);
        return medicationRecordMapper.selectPage(page, wrapper);
    }
    
    @Override
    public MedicationRecord getMedicationById(Long id) {
        return medicationRecordMapper.selectById(id);
    }
    
    @Override
    public void addMedication(MedicationRecord record) {
        if (record.getStatus() == null) {
            record.setStatus(1); // 使用中
        }
        medicationRecordMapper.insert(record);
    }
    
    @Override
    public void updateMedication(MedicationRecord record) {
        medicationRecordMapper.updateById(record);
    }
    
    @Override
    public void deleteMedication(Long id) {
        medicationRecordMapper.deleteById(id);
    }
    
    @Override
    public List<MedicationRecord> getActiveMedications(Long elderlyId) {
        return medicationRecordMapper.selectActiveByElderlyId(elderlyId);
    }
    
    // ========== 症状记录相关 ==========
    
    @Override
    public Page<SymptomRecord> getSymptomPage(Page<SymptomRecord> page, Long elderlyId, String symptomType) {
        LambdaQueryWrapper<SymptomRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(elderlyId != null, SymptomRecord::getElderlyId, elderlyId)
               .eq(symptomType != null, SymptomRecord::getSymptomType, symptomType)
               .orderByDesc(SymptomRecord::getOnsetTime);
        return symptomRecordMapper.selectPage(page, wrapper);
    }
    
    @Override
    public SymptomRecord getSymptomById(Long id) {
        return symptomRecordMapper.selectById(id);
    }
    
    @Override
    public void addSymptom(SymptomRecord record) {
        if (record.getOnsetTime() == null) {
            record.setOnsetTime(LocalDateTime.now());
        }
        symptomRecordMapper.insert(record);
    }
    
    @Override
    public void updateSymptom(SymptomRecord record) {
        symptomRecordMapper.updateById(record);
    }
    
    @Override
    public void deleteSymptom(Long id) {
        symptomRecordMapper.deleteById(id);
    }
    
    @Override
    public List<SymptomRecord> getRecentSymptoms(Long elderlyId, Integer days) {
        return symptomRecordMapper.selectRecentByElderlyId(elderlyId, days);
    }
}
