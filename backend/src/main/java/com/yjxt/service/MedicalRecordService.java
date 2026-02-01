package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.MedicalRecord;

import java.util.List;

/**
 * 诊疗记录服务接口
 */
public interface MedicalRecordService {
    
    /**
     * 获取诊疗记录分页列表
     */
    Page<MedicalRecord> getPage(Page<MedicalRecord> page, Long elderlyId, Long doctorId, Integer recordType, Integer status);
    
    /**
     * 获取诊疗记录详情
     */
    MedicalRecord getById(Long id);
    
    /**
     * 新增诊疗记录
     */
    void add(MedicalRecord record);
    
    /**
     * 修改诊疗记录
     */
    void update(MedicalRecord record);
    
    /**
     * 删除诊疗记录
     */
    void delete(Long id);
    
    /**
     * 根据患者ID获取诊疗记录列表
     */
    List<MedicalRecord> getByElderlyId(Long elderlyId);
}
