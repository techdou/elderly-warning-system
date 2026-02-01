package com.yjxt.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.MedicalOrder;
import com.yjxt.mapper.MedicalOrderMapper;
import com.yjxt.service.MedicalOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 医嘱服务实现
 */
@Service
@RequiredArgsConstructor
public class MedicalOrderServiceImpl implements MedicalOrderService {
    
    private final MedicalOrderMapper medicalOrderMapper;
    
    @Override
    public Page<MedicalOrder> getPage(Page<MedicalOrder> page, Long elderlyId, Long doctorId, Integer orderType, Integer status) {
        return medicalOrderMapper.selectPageWithDetail(page, elderlyId, doctorId, orderType, status);
    }
    
    @Override
    public MedicalOrder getById(Long id) {
        return medicalOrderMapper.selectDetailById(id);
    }
    
    @Override
    public void add(MedicalOrder order) {
        if (order.getStartTime() == null) {
            order.setStartTime(LocalDateTime.now());
        }
        if (order.getStatus() == null) {
            order.setStatus(0); // 已开立
        }
        medicalOrderMapper.insert(order);
    }
    
    @Override
    public void update(MedicalOrder order) {
        medicalOrderMapper.updateById(order);
    }
    
    @Override
    public void delete(Long id) {
        medicalOrderMapper.deleteById(id);
    }
    
    @Override
    public void updateStatus(Long id, Integer status, String reason) {
        MedicalOrder order = medicalOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("医嘱不存在");
        }
        order.setStatus(status);
        if (status == 2) { // 已停止
            order.setStopReason(reason);
            order.setStopTime(LocalDateTime.now());
        }
        medicalOrderMapper.updateById(order);
    }
    
    @Override
    public List<MedicalOrder> getByElderlyId(Long elderlyId) {
        return medicalOrderMapper.selectByElderlyId(elderlyId);
    }
    
    @Override
    public List<MedicalOrder> getActiveByElderlyId(Long elderlyId) {
        return medicalOrderMapper.selectActiveByElderlyId(elderlyId);
    }
}
