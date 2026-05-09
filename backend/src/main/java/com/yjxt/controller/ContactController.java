package com.yjxt.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yjxt.common.Result;
import com.yjxt.entity.*;
import com.yjxt.mapper.*;
import com.yjxt.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 家属沟通消息控制器
 */
@RestController
@RequestMapping("/contact")
@RequiredArgsConstructor
public class ContactController {
    
    private final ContactMessageMapper contactMessageMapper;
    private final SysUserMapper sysUserMapper;
    private final FamilyBindingMapper familyBindingMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final GridWorkerMapper gridWorkerMapper;
    
    /**
     * 获取沟通对象列表（随访人员端获取家属列表，家属端获取随访人员）
     */
    @GetMapping("/contacts")
    public Result<List<Map<String, Object>>> getContactList() {
        Long userId = SecurityUtils.getCurrentUserId();
        String role = SecurityUtils.getCurrentRole();
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        if ("followup".equals(role) || "grid_admin".equals(role) || "grid_worker".equals(role)) {
            // 随访人员获取负责的老人对应的家属
            LambdaQueryWrapper<GridWorker> gwWrapper = new LambdaQueryWrapper<>();
            gwWrapper.eq(GridWorker::getUserId, userId).eq(GridWorker::getDeleted, 0)
                    .last("LIMIT 1");
            GridWorker worker = gridWorkerMapper.selectOne(gwWrapper);
            
            // 获取负责的老人（与网格老人列表保持一致的逻辑）
            LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
            if (worker != null) {
                // 通过 grid_worker_id 或 create_by 关联
                elderlyWrapper.and(w -> w.eq(ElderlyInfo::getGridWorkerId, worker.getId())
                                         .or()
                                         .eq(ElderlyInfo::getCreateBy, userId));
            } else {
                // 没有网格员记录，只查该用户创建的老人
                elderlyWrapper.eq(ElderlyInfo::getCreateBy, userId);
            }
            elderlyWrapper.eq(ElderlyInfo::getDeleted, 0);
            List<ElderlyInfo> elderlyList = elderlyInfoMapper.selectList(elderlyWrapper);
            
            for (ElderlyInfo elderly : elderlyList) {
                // 获取老人绑定的家属
                LambdaQueryWrapper<FamilyBinding> bindingWrapper = new LambdaQueryWrapper<>();
                bindingWrapper.eq(FamilyBinding::getElderlyId, elderly.getId())
                              .eq(FamilyBinding::getStatus, 1)
                              .eq(FamilyBinding::getDeleted, 0);
                List<FamilyBinding> bindings = familyBindingMapper.selectList(bindingWrapper);
                
                for (FamilyBinding binding : bindings) {
                    SysUser familyUser = sysUserMapper.selectById(binding.getFamilyUserId());
                    if (familyUser != null) {
                        Map<String, Object> contact = new HashMap<>();
                        contact.put("id", binding.getFamilyUserId());
                        contact.put("name", familyUser.getRealName());
                        contact.put("phone", familyUser.getPhone());
                        contact.put("elderlyId", elderly.getId());
                        contact.put("elderlyName", elderly.getName());
                        contact.put("elderlyRisk", getElderlyRisk(elderly.getId()));
                        contact.put("unread", getUnreadCount(userId, binding.getFamilyUserId(), elderly.getId()));
                        result.add(contact);
                    }
                }
            }
        } else if ("family".equals(role)) {
            // 家属获取绑定老人的随访人员
            LambdaQueryWrapper<FamilyBinding> bindingWrapper = new LambdaQueryWrapper<>();
            bindingWrapper.eq(FamilyBinding::getFamilyUserId, userId)
                          .eq(FamilyBinding::getStatus, 1)
                          .eq(FamilyBinding::getDeleted, 0);
            List<FamilyBinding> bindings = familyBindingMapper.selectList(bindingWrapper);

            // 收集已处理的 elderlyId，避免重复
            java.util.Set<Long> processedElderlyIds = new java.util.HashSet<>();

            for (FamilyBinding binding : bindings) {
                processedElderlyIds.add(binding.getElderlyId());
                ElderlyInfo elderly = elderlyInfoMapper.selectById(binding.getElderlyId());
                if (elderly != null) {
                    SysUser workerUser = null;
                    Long workerUserId = null;

                    // 优先通过 grid_worker_id 查找随访人员
                    if (elderly.getGridWorkerId() != null) {
                        GridWorker worker = gridWorkerMapper.selectById(elderly.getGridWorkerId());
                        if (worker != null) {
                            workerUser = sysUserMapper.selectById(worker.getUserId());
                            workerUserId = worker.getUserId();
                        }
                    }

                    // 如果没有 grid_worker_id，尝试通过 create_by 查找随访人员
                    if (workerUser == null && elderly.getCreateBy() != null) {
                        SysUser creator = sysUserMapper.selectById(elderly.getCreateBy());
                        if (creator != null && "followup".equals(creator.getRoleCode())) {
                            workerUser = creator;
                            workerUserId = creator.getId();
                        }
                    }

                    if (workerUser != null) {
                        Map<String, Object> contact = new HashMap<>();
                        contact.put("id", workerUserId);
                        contact.put("name", workerUser.getRealName());
                        contact.put("phone", workerUser.getPhone());
                        contact.put("elderlyId", elderly.getId());
                        contact.put("elderlyName", elderly.getName());
                        contact.put("elderlyRisk", getElderlyRisk(elderly.getId()));
                        contact.put("unread", getUnreadCount(userId, workerUserId, elderly.getId()));
                        result.add(contact);
                    }
                }
            }

            // 补充：从消息记录中查找和随访员有过沟通但尚未绑定的老人
            LambdaQueryWrapper<ContactMessage> msgWrapper = new LambdaQueryWrapper<>();
            msgWrapper.eq(ContactMessage::getReceiverId, userId)
                      .eq(ContactMessage::getDeleted, 0)
                      .isNotNull(ContactMessage::getElderlyId);
            List<ContactMessage> incomingMessages = contactMessageMapper.selectList(msgWrapper);

            for (ContactMessage msg : incomingMessages) {
                Long elderlyId = msg.getElderlyId();
                if (elderlyId != null && !processedElderlyIds.contains(elderlyId)) {
                    processedElderlyIds.add(elderlyId);
                    ElderlyInfo elderly = elderlyInfoMapper.selectById(elderlyId);
                    if (elderly != null) {
                        SysUser workerUser = sysUserMapper.selectById(msg.getSenderId());
                        if (workerUser != null) {
                            Map<String, Object> contact = new HashMap<>();
                            contact.put("id", msg.getSenderId());
                            contact.put("name", workerUser.getRealName());
                            contact.put("phone", workerUser.getPhone());
                            contact.put("elderlyId", elderly.getId());
                            contact.put("elderlyName", elderly.getName());
                            contact.put("elderlyRisk", getElderlyRisk(elderly.getId()));
                            contact.put("unread", getUnreadCount(userId, msg.getSenderId(), elderly.getId()));
                            result.add(contact);
                        }
                    }
                }
            }
        }
        
        return Result.success(result);
    }
    
    /**
     * 获取消息列表
     */
    @GetMapping("/messages")
    public Result<List<Map<String, Object>>> getMessages(
            @RequestParam Long contactId,
            @RequestParam Long elderlyId) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        LambdaQueryWrapper<ContactMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContactMessage::getElderlyId, elderlyId)
               .and(w -> w.and(w1 -> w1.eq(ContactMessage::getSenderId, userId)
                                       .eq(ContactMessage::getReceiverId, contactId))
                          .or(w2 -> w2.eq(ContactMessage::getSenderId, contactId)
                                      .eq(ContactMessage::getReceiverId, userId)))
               .eq(ContactMessage::getDeleted, 0)
               .orderByAsc(ContactMessage::getSendTime);
        
        List<ContactMessage> messages = contactMessageMapper.selectList(wrapper);
        
        // 标记为已读
        LambdaUpdateWrapper<ContactMessage> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ContactMessage::getElderlyId, elderlyId)
                     .eq(ContactMessage::getSenderId, contactId)
                     .eq(ContactMessage::getReceiverId, userId)
                     .eq(ContactMessage::getIsRead, 0)
                     .set(ContactMessage::getIsRead, 1);
        contactMessageMapper.update(null, updateWrapper);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        
        List<Map<String, Object>> result = messages.stream().map(msg -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", msg.getId());
            map.put("content", msg.getContent());
            map.put("time", msg.getSendTime().format(formatter));
            map.put("type", msg.getSenderId().equals(userId) ? "sent" : "received");
            return map;
        }).collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    /**
     * 发送消息
     */
    @PostMapping("/send")
    public Result<Void> sendMessage(@RequestBody Map<String, Object> params) {
        Long userId = SecurityUtils.getCurrentUserId();
        String role = SecurityUtils.getCurrentRole();
        
        Long contactId = Long.valueOf(params.get("contactId").toString());
        Long elderlyId = Long.valueOf(params.get("elderlyId").toString());
        String content = params.get("content").toString();
        
        ContactMessage message = new ContactMessage();
        message.setElderlyId(elderlyId);
        message.setSenderId(userId);
        message.setSenderType("family".equals(role) ? 1 : 2);
        message.setReceiverId(contactId);
        message.setReceiverType("family".equals(role) ? 2 : 1);
        message.setContent(content);
        message.setMessageType(1);
        message.setIsRead(0);
        message.setSendTime(LocalDateTime.now());
        
        contactMessageMapper.insert(message);
        
        return Result.success("发送成功", null);
    }
    
    /**
     * 获取未读消息数量
     */
    private int getUnreadCount(Long userId, Long contactId, Long elderlyId) {
        LambdaQueryWrapper<ContactMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ContactMessage::getElderlyId, elderlyId)
               .eq(ContactMessage::getSenderId, contactId)
               .eq(ContactMessage::getReceiverId, userId)
               .eq(ContactMessage::getIsRead, 0)
               .eq(ContactMessage::getDeleted, 0);
        return contactMessageMapper.selectCount(wrapper).intValue();
    }
    
    /**
     * 获取老人风险等级
     */
    private String getElderlyRisk(Long elderlyId) {
        // 简化处理，实际应根据健康数据计算
        return "medium";
    }
}
