package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.Referral;

import java.util.List;

/**
 * 转诊服务接口
 */
public interface ReferralService {
    
    /**
     * 获取转诊列表（分页）
     */
    Page<Referral> getReferralPage(Page<Referral> page, Long elderlyId, Long doctorId, Integer status);
    
    /**
     * 获取转诊详情
     */
    Referral getReferralById(Long id);
    
    /**
     * 创建转诊
     */
    void createReferral(Referral referral);
    
    /**
     * 更新转诊
     */
    void updateReferral(Referral referral);
    
    /**
     * 更新转诊状态
     */
    void updateStatus(Long id, Integer status);
    
    /**
     * 完成转诊
     */
    void completeReferral(Long id, String result, String feedback);
    
    /**
     * 取消转诊
     */
    void cancelReferral(Long id, String reason);
    
    /**
     * 根据老年人ID获取转诊列表
     */
    List<Referral> getByElderlyId(Long elderlyId);
    
    /**
     * 根据医生ID获取转诊列表
     */
    List<Referral> getByDoctorId(Long doctorId);
}
