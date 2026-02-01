package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 问诊消息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("consultation_message")
public class ConsultationMessage extends BaseEntity {
    
    /**
     * 问诊ID
     */
    private Long consultationId;
    
    /**
     * 发送人ID
     */
    private Long senderId;
    
    /**
     * 发送人类型（1-家属，2-医生）
     */
    private Integer senderType;
    
    /**
     * 消息类型（1-文字，2-图片，3-语音）
     */
    private Integer messageType;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 附件URL
     */
    private String attachmentUrl;
    
    /**
     * 发送时间
     */
    private LocalDateTime sendTime;
    
    /**
     * 是否已读（0-未读，1-已读）
     */
    private Integer isRead;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 发送人姓名（关联查询）
     */
    @TableField(exist = false)
    private String senderName;
}
