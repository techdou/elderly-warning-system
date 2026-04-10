package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.entity.FamilyBinding;
import com.yjxt.mapper.ElderlyInfoMapper;
import com.yjxt.mapper.FamilyBindingMapper;
import com.yjxt.service.GuardianService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 监护人代管服务实现
 */
@Service
@RequiredArgsConstructor
public class GuardianServiceImpl implements GuardianService {

    private final FamilyBindingMapper familyBindingMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;

    @Override
    @Transactional
    public void bindGuardian(Long guardianUserId, String elderlyIdCard,
                             String relationship,
                             Boolean canFillReport, Boolean canReceiveAlert, Boolean canViewOrder) {
        // 按身份证找患者（患者可无账号）
        LambdaQueryWrapper<ElderlyInfo> eq = new LambdaQueryWrapper<>();
        eq.eq(ElderlyInfo::getIdCard, elderlyIdCard).eq(ElderlyInfo::getDeleted, 0);
        ElderlyInfo elderly = elderlyInfoMapper.selectOne(eq);
        if (elderly == null) {
            throw new RuntimeException("未找到该身份证对应的患者档案");
        }

        // 检查是否已有绑定
        FamilyBinding existing = familyBindingMapper.selectByFamilyAndElderly(guardianUserId, elderly.getId());
        if (existing != null && existing.getStatus() == 1) {
            throw new RuntimeException("已绑定该患者，请勿重复操作");
        }

        if (existing != null) {
            // 重新激活并更新授权
            existing.setStatus(1);
            existing.setRelationship(relationship);
            existing.setCanFillReport(Boolean.TRUE.equals(canFillReport) ? 1 : 0);
            existing.setCanReceiveAlert(Boolean.TRUE.equals(canReceiveAlert) ? 1 : 0);
            existing.setCanViewMedicalOrder(Boolean.TRUE.equals(canViewOrder) ? 1 : 0);
            existing.setBindtime(LocalDateTime.now());
            familyBindingMapper.updateById(existing);
        } else {
            FamilyBinding binding = new FamilyBinding();
            binding.setFamilyUserId(guardianUserId);
            binding.setElderlyId(elderly.getId());
            binding.setRelationship(relationship);
            binding.setIsPrimary(0);
            binding.setStatus(1);
            binding.setCanFillReport(Boolean.TRUE.equals(canFillReport) ? 1 : 0);
            binding.setCanReceiveAlert(Boolean.TRUE.equals(canReceiveAlert) ? 1 : 0);
            binding.setCanViewMedicalOrder(Boolean.TRUE.equals(canViewOrder) ? 1 : 0);
            binding.setBindtime(LocalDateTime.now());
            familyBindingMapper.insert(binding);
        }
    }

    @Override
    public void updateAuthScope(Long bindingId, Boolean canFillReport,
                                Boolean canReceiveAlert, Boolean canViewOrder) {
        FamilyBinding binding = familyBindingMapper.selectById(bindingId);
        if (binding == null) throw new RuntimeException("绑定关系不存在");
        binding.setCanFillReport(Boolean.TRUE.equals(canFillReport) ? 1 : 0);
        binding.setCanReceiveAlert(Boolean.TRUE.equals(canReceiveAlert) ? 1 : 0);
        binding.setCanViewMedicalOrder(Boolean.TRUE.equals(canViewOrder) ? 1 : 0);
        familyBindingMapper.updateById(binding);
    }

    @Override
    public void unbind(Long bindingId) {
        FamilyBinding binding = familyBindingMapper.selectById(bindingId);
        if (binding == null) throw new RuntimeException("绑定关系不存在");
        binding.setStatus(0);
        familyBindingMapper.updateById(binding);
    }

    @Override
    public List<FamilyBinding> getByGuardianUserId(Long guardianUserId) {
        return familyBindingMapper.selectByFamilyUserId(guardianUserId);
    }

    @Override
    public List<FamilyBinding> getByElderlyId(Long elderlyId) {
        return familyBindingMapper.selectByElderlyId(elderlyId);
    }

    @Override
    public boolean canFill(Long guardianUserId, Long elderlyId) {
        FamilyBinding b = getBinding(guardianUserId, elderlyId);
        return b != null && Integer.valueOf(1).equals(b.getCanFillReport());
    }

    @Override
    public boolean canAlert(Long guardianUserId, Long elderlyId) {
        FamilyBinding b = getBinding(guardianUserId, elderlyId);
        return b != null && Integer.valueOf(1).equals(b.getCanReceiveAlert());
    }

    @Override
    public boolean canViewOrder(Long guardianUserId, Long elderlyId) {
        FamilyBinding b = getBinding(guardianUserId, elderlyId);
        return b != null && Integer.valueOf(1).equals(b.getCanViewMedicalOrder());
    }

    private FamilyBinding getBinding(Long guardianUserId, Long elderlyId) {
        FamilyBinding b = familyBindingMapper.selectByFamilyAndElderly(guardianUserId, elderlyId);
        return (b != null && b.getStatus() == 1) ? b : null;
    }
}
