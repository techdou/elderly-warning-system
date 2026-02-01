package com.yjxt.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.Consultation;
import com.yjxt.entity.ConsultationMessage;
import com.yjxt.mapper.ConsultationMapper;
import com.yjxt.mapper.ConsultationMessageMapper;
import com.yjxt.service.ConsultationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 问诊服务实现
 */
@Service
@RequiredArgsConstructor
public class ConsultationServiceImpl implements ConsultationService {
    
    private final ConsultationMapper consultationMapper;
    private final ConsultationMessageMapper consultationMessageMapper;
    
    @Override
    public Page<Consultation> getPage(Page<Consultation> page, Long familyId, Long doctorId, Long elderlyId, Integer status) {
        // 使用带关联信息的分页查询
        return consultationMapper.selectPageWithDetails(page, familyId, doctorId, elderlyId, status);
    }
    
    @Override
    public Consultation getById(Long id) {
        return consultationMapper.selectDetailById(id);
    }
    
    @Override
    public void add(Consultation consultation) {
        consultation.setStatus(0); // 待接诊
        consultationMapper.insert(consultation);
    }
    
    @Override
    public void accept(Long id, Long doctorId) {
        Consultation consultation = consultationMapper.selectById(id);
        if (consultation == null) {
            throw new RuntimeException("问诊不存在");
        }
        if (consultation.getStatus() != 0) {
            throw new RuntimeException("该问诊已被接诊或已结束");
        }
        consultation.setDoctorId(doctorId);
        consultation.setStatus(1); // 进行中
        consultation.setStartTime(LocalDateTime.now());
        consultationMapper.updateById(consultation);
    }
    
    @Override
    @Transactional
    public void complete(Long id, String diagnosis, String suggestion, String prescription) {
        Consultation consultation = consultationMapper.selectById(id);
        if (consultation == null) {
            throw new RuntimeException("问诊不存在");
        }
        if (consultation.getStatus() != 1) {
            throw new RuntimeException("只有进行中的问诊才能完成");
        }
        consultation.setStatus(2); // 已完成
        consultation.setEndTime(LocalDateTime.now());
        consultation.setDiagnosis(diagnosis);
        consultation.setSuggestion(suggestion);
        consultation.setPrescription(prescription);
        consultationMapper.updateById(consultation);
    }
    
    @Override
    public void cancel(Long id, String reason) {
        Consultation consultation = consultationMapper.selectById(id);
        if (consultation == null) {
            throw new RuntimeException("问诊不存在");
        }
        if (consultation.getStatus() == 2) {
            throw new RuntimeException("已完成的问诊不能取消");
        }
        consultation.setStatus(3); // 已取消
        consultation.setCancelReason(reason);
        consultationMapper.updateById(consultation);
    }
    
    @Override
    public void sendMessage(ConsultationMessage message) {
        message.setSendTime(LocalDateTime.now());
        message.setIsRead(0);
        consultationMessageMapper.insert(message);
    }
    
    @Override
    public List<ConsultationMessage> getMessages(Long consultationId) {
        return consultationMessageMapper.selectByConsultationId(consultationId);
    }
}
