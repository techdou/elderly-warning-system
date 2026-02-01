package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.Notification;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知控制器
 */
@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    
    /**
     * 获取通知列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<Notification>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String notifyType,
            @RequestParam(required = false) Integer isRead) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<Notification> pageResult = notificationService.getNotificationPage(
            new Page<>(page, pageSize), userId, notifyType, isRead);
        return Result.success(PageResult.of(pageResult));
    }
    
    /**
     * 获取未读通知列表
     */
    @GetMapping("/unread")
    public Result<List<Notification>> getUnread() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Notification> list = notificationService.getUnreadNotifications(userId);
        return Result.success(list);
    }
    
    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread/count")
    public Result<Map<String, Object>> getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        Long count = notificationService.getUnreadCount(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }
    
    /**
     * 标记通知为已读
     */
    @PostMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return Result.success();
    }
    
    /**
     * 标记所有通知为已读
     */
    @PostMapping("/read/all")
    public Result<Void> markAllAsRead() {
        Long userId = SecurityUtils.getCurrentUserId();
        notificationService.markAllAsRead(userId);
        return Result.success();
    }
    
    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return Result.success();
    }
}
