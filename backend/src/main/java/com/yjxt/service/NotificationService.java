package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.Notification;

import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService {
    
    /**
     * 发送通知
     * @param notification 通知对象
     */
    void sendNotification(Notification notification);
    
    /**
     * 发送预警通知
     * @param userId 接收用户ID
     * @param alertId 预警ID
     * @param title 标题
     * @param content 内容
     * @param priority 优先级
     */
    void sendAlertNotification(Long userId, Long alertId, String title, String content, Integer priority);
    
    /**
     * 发送任务通知
     * @param userId 接收用户ID
     * @param taskId 任务ID
     * @param title 标题
     * @param content 内容
     */
    void sendTaskNotification(Long userId, Long taskId, String title, String content);
    
    /**
     * 发送问诊通知
     * @param userId 接收用户ID
     * @param consultId 问诊ID
     * @param title 标题
     * @param content 内容
     */
    void sendConsultNotification(Long userId, Long consultId, String title, String content);
    
    /**
     * 发送系统通知
     * @param userId 接收用户ID
     * @param title 标题
     * @param content 内容
     */
    void sendSystemNotification(Long userId, String title, String content);
    
    /**
     * 获取用户通知列表（分页）
     * @param page 分页对象
     * @param userId 用户ID
     * @param notifyType 通知类型
     * @param isRead 是否已读
     */
    Page<Notification> getNotificationPage(Page<Notification> page, Long userId, String notifyType, Integer isRead);
    
    /**
     * 获取用户未读通知列表
     * @param userId 用户ID
     */
    List<Notification> getUnreadNotifications(Long userId);
    
    /**
     * 获取用户未读通知数量
     * @param userId 用户ID
     */
    Long getUnreadCount(Long userId);
    
    /**
     * 标记通知为已读
     * @param id 通知ID
     */
    void markAsRead(Long id);
    
    /**
     * 标记用户所有通知为已读
     * @param userId 用户ID
     */
    void markAllAsRead(Long userId);
    
    /**
     * 删除通知
     * @param id 通知ID
     */
    void deleteNotification(Long id);
}
