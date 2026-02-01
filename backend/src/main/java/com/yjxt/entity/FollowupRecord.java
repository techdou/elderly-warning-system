package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 随访记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("followup_record")
public class FollowupRecord extends BaseEntity {
    
    /**
     * 随访任务ID
     */
    private Long taskId;
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 随访人员ID
     */
    private Long workerId;
    
    /**
     * 随访方式（1-电话，2-上门，3-视频）
     */
    private Integer followupMethod;
    
    /**
     * 随访时间
     */
    private LocalDateTime followupTime;
    
    /**
     * 健康状况评价（1-良好，2-一般，3-较差）
     */
    private Integer healthStatus;
    
    /**
     * 用药依从性（1-良好，2-一般，3-较差）
     */
    private Integer medicationCompliance;
    
    /**
     * 生活方式评价（1-良好，2-一般，3-较差）
     */
    private Integer lifestyleStatus;
    
    /**
     * 心理状态评价（1-良好，2-一般，3-较差）
     */
    private Integer mentalStatus;
    
    /**
     * 随访内容
     */
    private String content;
    
    /**
     * 健康指导建议
     */
    private String suggestion;
    
    /**
     * 发现的问题
     */
    private String problems;
    
    /**
     * 处理措施
     */
    private String measures;
    
    /**
     * 下次随访建议
     */
    private String nextFollowupAdvice;
    
    /**
     * 备注
     */
    private String remark;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 老年人姓名（关联查询）
     */
    @TableField(exist = false)
    private String elderlyName;
    
    /**
     * 随访人员姓名（关联查询）
     */
    @TableField(exist = false)
    private String workerName;
}
