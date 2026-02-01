package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.Referral;
import com.yjxt.mapper.ReferralMapper;
import com.yjxt.service.ReferralService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 转诊服务实现
 */
@Service
@RequiredArgsConstructor
public class ReferralServiceImpl implements ReferralService {
    
    private final ReferralMapper referralMapper;
    
    @Override
    public Page<Referral> getReferralPage(Page<Referral> page, Long elderlyId, Long doctorId, Integer status) {
        LambdaQueryWrapper<Referral> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(elderlyId != null, Referral::getElderlyId, elderlyId)
               .eq(doctorId != null, Referral::getDoctorId, doctorId)
               .eq(status != null, Referral::getStatus, status)
               .orderByDesc(Referral::getReferralTime);
        return referralMapper.selectPage(page, wrapper);
    }
    
    @Override
    public Referral getReferralById(Long id) {
        return referralMapper.selectById(id);
    }
    
    @Override
    public void createReferral(Referral referral) {
        if (referral.getReferralTime() == null) {
            referral.setReferralTime(LocalDateTime.now());
        }
        if (referral.getStatus() == null) {
            referral.setStatus(0); // 待转诊
        }
        if (referral.getReferralType() == null) {
            referral.setReferralType(1); // 门诊转诊
        }
        if (referral.getUrgencyLevel() == null) {
            referral.setUrgencyLevel(1); // 一般
        }
        referralMapper.insert(referral);
    }
    
    @Override
    public void updateReferral(Referral referral) {
        referralMapper.updateById(referral);
    }
    
    @Override
    public void updateStatus(Long id, Integer status) {
        Referral referral = referralMapper.selectById(id);
        if (referral == null) {
            throw new RuntimeException("转诊记录不存在");
        }
        referral.setStatus(status);
        referralMapper.updateById(referral);
    }
    
    @Override
    public void completeReferral(Long id, String result, String feedback) {
        Referral referral = referralMapper.selectById(id);
        if (referral == null) {
            throw new RuntimeException("转诊记录不存在");
        }
        referral.setStatus(3); // 已完成
        referral.setResult(result);
        referral.setFeedback(feedback);
        referral.setCompleteTime(LocalDateTime.now());
        referralMapper.updateById(referral);
    }
    
    @Override
    public void cancelReferral(Long id, String reason) {
        Referral referral = referralMapper.selectById(id);
        if (referral == null) {
            throw new RuntimeException("转诊记录不存在");
        }
        referral.setStatus(4); // 已取消
        referral.setCancelReason(reason);
        referralMapper.updateById(referral);
    }
    
    @Override
    public List<Referral> getByElderlyId(Long elderlyId) {
        return referralMapper.selectByElderlyId(elderlyId);
    }
    
    @Override
    public List<Referral> getByDoctorId(Long doctorId) {
        return referralMapper.selectByDoctorId(doctorId);
    }
}
