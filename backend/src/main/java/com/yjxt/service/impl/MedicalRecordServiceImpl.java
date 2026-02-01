package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.MedicalRecord;
import com.yjxt.mapper.MedicalRecordMapper;
import com.yjxt.service.MedicalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 诊疗记录服务实现
 */
@Service
@RequiredArgsConstructor
public class MedicalRecordServiceImpl implements MedicalRecordService {
    
    private final MedicalRecordMapper medicalRecordMapper;
    
    @Override
    public Page<MedicalRecord> getPage(Page<MedicalRecord> page, Long elderlyId, Long doctorId, Integer recordType, Integer status) {
        LambdaQueryWrapper<MedicalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(elderlyId != null, MedicalRecord::getElderlyId, elderlyId)
               .eq(doctorId != null, MedicalRecord::getDoctorId, doctorId)
               .eq(recordType != null, MedicalRecord::getRecordType, recordType)
               .eq(status != null, MedicalRecord::getStatus, status)
               .orderByDesc(MedicalRecord::getVisitTime);
        return medicalRecordMapper.selectPage(page, wrapper);
    }
    
    @Override
    public MedicalRecord getById(Long id) {
        return medicalRecordMapper.selectDetailById(id);
    }
    
    @Override
    public void add(MedicalRecord record) {
        if (record.getVisitTime() == null) {
            record.setVisitTime(LocalDateTime.now());
        }
        if (record.getStatus() == null) {
            record.setStatus(1); // 默认已提交
        }
        medicalRecordMapper.insert(record);
    }
    
    @Override
    public void update(MedicalRecord record) {
        medicalRecordMapper.updateById(record);
    }
    
    @Override
    public void delete(Long id) {
        medicalRecordMapper.deleteById(id);
    }
    
    @Override
    public List<MedicalRecord> getByElderlyId(Long elderlyId) {
        return medicalRecordMapper.selectByElderlyId(elderlyId);
    }
}
