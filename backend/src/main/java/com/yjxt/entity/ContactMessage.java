package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 家属沟通消息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("contact_message")
public class ContactMessage extends BaseEntity {
    
    /**
     * 老年人ID（用于关联家属和随访人员）
     */
    private Long elderlyId;
    
    /**
     * 发送人ID
     */
    private Long senderId;
    
    /**
     * 发送人类型（1-家属，2-随访人员）
     */
    private Integer senderType;
    
    /**
     * 接收人ID
     */
    private Long receiverId;
    
    /**
     * 接收人类型（1-家属，2-随访人员）
     */
    private Integer receiverType;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 消息类型（1-文字，2-图片）
     */
    private Integer messageType;
    
    /**
     * 是否已读（0-未读，1-已读）
     */
    private Integer isRead;
    
    /**
     * 发送时间
     */
    private LocalDateTime sendTime;
    
    // ========== 覆盖父类字段（数据库表无此字段） ==========
    
    /**
     * 创建人ID（覆盖父类，该表无此字段）
     */
    @TableField(exist = false)
    private Long createBy;
    
    /**
     * 更新人ID（覆盖父类，该表无此字段）
     */
    @TableField(exist = false)
    private Long updateBy;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 发送人姓名
     */
    @TableField(exist = false)
    private String senderName;
    
    /**
     * 接收人姓名
     */
    @TableField(exist = false)
    private String receiverName;
    
    /**
     * 老年人姓名
     */
    @TableField(exist = false)
    private String elderlyName;
}
