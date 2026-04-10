package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.DrugPrescription;

import java.util.List;

/**
 * 处方管理 Service
 */
public interface DrugPrescriptionService {

    /** 分页查询处方列表 */
    Page<DrugPrescription> getPage(Page<DrugPrescription> page, Long elderlyId, Long doctorId, Integer status);

    /** 查询患者处方列表 */
    List<DrugPrescription> getByElderlyId(Long elderlyId);

    /** 获取处方详情（含明细） */
    DrugPrescription getDetailById(Long id);

    /** 开具处方（含明细一并保存） */
    void createPrescription(DrugPrescription prescription);

    /** 作废处方 */
    void cancelPrescription(Long id, String reason);

    /** 确认取药 */
    void confirmPickup(Long id);
}
