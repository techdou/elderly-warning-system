package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.Consultation;
import com.yjxt.entity.ConsultationMessage;

import java.util.List;

/**
 * 问诊服务接口
 */
public interface ConsultationService {
    
    /**
     * 获取问诊分页列表
     */
    Page<Consultation> getPage(Page<Consultation> page, Long familyId, Long doctorId, Long elderlyId, Integer status);
    
    /**
     * 获取问诊详情
     */
    Consultation getById(Long id);
    
    /**
     * 创建问诊
     */
    void add(Consultation consultation);
    
    /**
     * 接诊
     */
    void accept(Long id, Long doctorId);
    
    /**
     * 完成问诊
     */
    void complete(Long id, String diagnosis, String suggestion, String prescription);
    
    /**
     * 取消问诊
     */
    void cancel(Long id, String reason);
    
    /**
     * 发送消息
     */
    void sendMessage(ConsultationMessage message);
    
    /**
     * 获取问诊消息列表
     */
    List<ConsultationMessage> getMessages(Long consultationId);
}
