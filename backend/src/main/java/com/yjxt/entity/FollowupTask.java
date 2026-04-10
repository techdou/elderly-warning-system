package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 随访任务实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("followup_task")
public class FollowupTask extends BaseEntity {
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 随访人员ID
     */
    private Long workerId;
    
    /**
     * 任务类型（1-定期随访，2-异常随访，3-用药随访，4-健康评估）
     */
    private Integer taskType;
    
    /**
     * 任务来源（1-系统自动，2-人工创建，3-预警触发）
     */
    private Integer taskSource;
    
    /**
     * 关联预警ID
     */
    private Long alertId;
    
    /**
     * 计划随访时间
     */
    private LocalDateTime planTime;
    
    /**
     * 实际随访时间
     */
    private LocalDateTime actualTime;
    
    /**
     * 状态（0-待执行，1-执行中，2-已完成，3-已取消）
     */
    private Integer status;

    /**
     * 优先级（1-普通，2-重要，3-高优先级）
     */
    private Integer priority;

    /**
     * 任务场景（normal-常规，key_population-重点人群，mental_risk-精神风险）
     */
    private String taskScene;
    
    /**
     * 任务说明
     */
    private String description;
    
    /**
     * 完成备注
     */
    private String completeRemark;
    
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
