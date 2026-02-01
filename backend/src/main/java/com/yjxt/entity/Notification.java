package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 通知实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification")
public class Notification extends BaseEntity {
    
    /**
     * 接收用户ID
     */
    private Long userId;
    
    /**
     * 通知类型（alert-预警通知，task-任务通知，consult-问诊通知，system-系统通知）
     */
    private String notifyType;
    
    /**
     * 通知标题
     */
    private String title;
    
    /**
     * 通知内容
     */
    private String content;
    
    /**
     * 关联业务ID（如预警ID、任务ID等）
     */
    private Long bizId;
    
    /**
     * 关联业务类型（alert_event, followup_task, consultation等）
     */
    private String bizType;
    
    /**
     * 优先级（1-普通，2-重要，3-紧急）
     */
    private Integer priority;
    
    /**
     * 是否已读（0-未读，1-已读）
     */
    private Integer isRead;
    
    /**
     * 阅读时间
     */
    private LocalDateTime readTime;
    
    /**
     * 发送时间
     */
    private LocalDateTime sendTime;
    
    /**
     * 备注
     */
    private String remark;
}
