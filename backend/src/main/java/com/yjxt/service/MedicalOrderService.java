package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.MedicalOrder;

import java.util.List;

/**
 * 医嘱服务接口
 */
public interface MedicalOrderService {
    
    /**
     * 获取医嘱分页列表
     */
    Page<MedicalOrder> getPage(Page<MedicalOrder> page, Long elderlyId, Long doctorId, Integer orderType, Integer status);
    
    /**
     * 获取医嘱详情
     */
    MedicalOrder getById(Long id);
    
    /**
     * 新增医嘱
     */
    void add(MedicalOrder order);
    
    /**
     * 修改医嘱
     */
    void update(MedicalOrder order);
    
    /**
     * 删除医嘱
     */
    void delete(Long id);
    
    /**
     * 更新医嘱状态
     */
    void updateStatus(Long id, Integer status, String reason);
    
    /**
     * 根据患者ID获取医嘱列表
     */
    List<MedicalOrder> getByElderlyId(Long elderlyId);
    
    /**
     * 根据患者ID获取有效医嘱列表
     */
    List<MedicalOrder> getActiveByElderlyId(Long elderlyId);
}
