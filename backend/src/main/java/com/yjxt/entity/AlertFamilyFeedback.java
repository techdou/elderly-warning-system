package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 家属反馈实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alert_family_feedback")
public class AlertFamilyFeedback extends BaseEntity {
    
    /**
     * 预警事件ID
     */
    private Long alertId;
    
    /**
     * 家属用户ID
     */
    private Long familyUserId;
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 反馈类型（1-确认处理结果，2-反馈问题，3-其他）
     */
    private Integer feedbackType;
    
    /**
     * 是否确认（0-未确认，1-已确认）
     */
    private Integer isConfirmed;
    
    /**
     * 满意度（1-非常满意，2-满意，3-一般，4-不满意，5-非常不满意）
     */
    private Integer satisfaction;
    
    /**
     * 反馈内容
     */
    private String feedbackContent;
    
    /**
     * 建议
     */
    private String suggestions;
    
    /**
     * 反馈时间
     */
    private LocalDateTime feedbackTime;
    
    /**
     * 备注
     */
    private String remark;
}
