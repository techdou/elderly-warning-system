package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.Consultation;
import com.yjxt.entity.ConsultationMessage;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.ConsultationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 问诊管理控制器
 */
@RestController
@RequestMapping("/consultation")
@RequiredArgsConstructor
public class ConsultationController {
    
    private final ConsultationService consultationService;
    
    /**
     * 获取问诊列表（分页）
     * 医生端：待接诊(status=0)显示所有，进行中/已完成只显示自己接诊的
     * 家属端：只显示自己发起的
     */
    @GetMapping("/list")
    public Result<PageResult<Consultation>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) Long familyId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) Integer status) {
        Page<Consultation> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String role = SecurityUtils.getCurrentRole();
        
        // 根据角色自动设置查询条件
        if ("doctor".equals(role)) {
            // 医生端：待接诊显示所有，进行中/已完成只显示自己的
            if (status != null && status == 0) {
                // 待接诊状态，不过滤doctorId，显示所有待接诊问诊
                doctorId = null;
            } else if (status != null && status > 0) {
                // 进行中或已完成，只显示自己接诊的
                doctorId = currentUserId;
            }
        } else if ("family".equals(role)) {
            // 家属端：只显示自己发起的
            familyId = currentUserId;
        }
        
        Page<Consultation> result = consultationService.getPage(page, familyId, doctorId, elderlyId, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取问诊详情
     */
    @GetMapping("/{id}")
    public Result<Consultation> getById(@PathVariable Long id) {
        Consultation consultation = consultationService.getById(id);
        return Result.success(consultation);
    }
    
    /**
     * 创建问诊
     */
    @PostMapping
    public Result<Void> create(@RequestBody Consultation consultation) {
        // 设置当前用户ID为家属ID
        if (consultation.getFamilyId() == null) {
            consultation.setFamilyId(SecurityUtils.getCurrentUserId());
        }
        consultationService.add(consultation);
        return Result.success();
    }
    
    /**
     * 接诊
     */
    @PostMapping("/{id}/accept")
    public Result<Void> accept(@PathVariable Long id) {
        Long doctorId = SecurityUtils.getCurrentUserId();
        consultationService.accept(id, doctorId);
        return Result.success();
    }
    
    /**
     * 回复问诊（发送消息）
     */
    @PostMapping("/{id}/reply")
    public Result<Void> reply(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        ConsultationMessage message = new ConsultationMessage();
        message.setConsultationId(id);
        message.setSenderId(SecurityUtils.getCurrentUserId());
        message.setSenderType((Integer) data.getOrDefault("senderType", 2)); // 默认医生
        message.setMessageType((Integer) data.getOrDefault("messageType", 1)); // 默认文字
        message.setContent((String) data.get("content"));
        message.setAttachmentUrl((String) data.get("attachmentUrl"));
        consultationService.sendMessage(message);
        return Result.success();
    }
    
    /**
     * 完成问诊
     */
    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        String diagnosis = (String) data.get("diagnosis");
        String suggestion = (String) data.get("suggestion");
        String prescription = (String) data.get("prescription");
        consultationService.complete(id, diagnosis, suggestion, prescription);
        return Result.success();
    }
    
    /**
     * 取消问诊
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        String reason = (String) data.get("reason");
        consultationService.cancel(id, reason);
        return Result.success();
    }
    
    /**
     * 获取问诊消息列表
     */
    @GetMapping("/{id}/messages")
    public Result<List<ConsultationMessage>> getMessages(@PathVariable Long id) {
        List<ConsultationMessage> messages = consultationService.getMessages(id);
        return Result.success(messages);
    }
}
