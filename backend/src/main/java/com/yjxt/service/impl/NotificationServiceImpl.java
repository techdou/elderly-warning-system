package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.Notification;
import com.yjxt.mapper.NotificationMapper;
import com.yjxt.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    
    private final NotificationMapper notificationMapper;
    
    @Override
    public void sendNotification(Notification notification) {
        if (notification.getSendTime() == null) {
            notification.setSendTime(LocalDateTime.now());
        }
        if (notification.getIsRead() == null) {
            notification.setIsRead(0);
        }
        if (notification.getPriority() == null) {
            notification.setPriority(1);
        }
        notificationMapper.insert(notification);
        log.info("发送通知: userId={}, type={}, title={}", 
            notification.getUserId(), notification.getNotifyType(), notification.getTitle());
    }
    
    @Override
    public void sendAlertNotification(Long userId, Long alertId, String title, String content, Integer priority) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setNotifyType("alert");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setBizId(alertId);
        notification.setBizType("alert_event");
        notification.setPriority(priority != null ? priority : 2);
        sendNotification(notification);
    }
    
    @Override
    public void sendTaskNotification(Long userId, Long taskId, String title, String content) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setNotifyType("task");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setBizId(taskId);
        notification.setBizType("followup_task");
        notification.setPriority(1);
        sendNotification(notification);
    }
    
    @Override
    public void sendConsultNotification(Long userId, Long consultId, String title, String content) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setNotifyType("consult");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setBizId(consultId);
        notification.setBizType("consultation");
        notification.setPriority(2);
        sendNotification(notification);
    }
    
    @Override
    public void sendSystemNotification(Long userId, String title, String content) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setNotifyType("system");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setPriority(1);
        sendNotification(notification);
    }
    
    @Override
    public Page<Notification> getNotificationPage(Page<Notification> page, Long userId, String notifyType, Integer isRead) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userId != null, Notification::getUserId, userId)
               .eq(notifyType != null, Notification::getNotifyType, notifyType)
               .eq(isRead != null, Notification::getIsRead, isRead)
               .orderByDesc(Notification::getSendTime);
        return notificationMapper.selectPage(page, wrapper);
    }
    
    @Override
    public List<Notification> getUnreadNotifications(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .eq(Notification::getIsRead, 0)
               .orderByDesc(Notification::getSendTime)
               .last("LIMIT 20");
        return notificationMapper.selectList(wrapper);
    }
    
    @Override
    public Long getUnreadCount(Long userId) {
        return notificationMapper.countUnread(userId);
    }
    
    @Override
    public void markAsRead(Long id) {
        Notification notification = notificationMapper.selectById(id);
        if (notification != null && notification.getIsRead() == 0) {
            notification.setIsRead(1);
            notification.setReadTime(LocalDateTime.now());
            notificationMapper.updateById(notification);
        }
    }
    
    @Override
    public void markAllAsRead(Long userId) {
        notificationMapper.markAllAsRead(userId);
    }
    
    @Override
    public void deleteNotification(Long id) {
        notificationMapper.deleteById(id);
    }
}
