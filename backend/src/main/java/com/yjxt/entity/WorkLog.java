package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 工作日志实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("work_log")
public class WorkLog extends BaseEntity {
    
    /**
     * 随访人员ID
     */
    private Long workerId;
    
    /**
     * 日志日期
     */
    private LocalDate logDate;
    
    /**
     * 日志类型（1-日常工作，2-随访记录，3-上门服务，4-会议培训，5-其他）
     */
    private Integer logType;
    
    /**
     * 日志标题
     */
    private String title;
    
    /**
     * 日志内容
     */
    private String content;
    
    /**
     * 工作时长（分钟）
     */
    private Integer workDuration;
    
    /**
     * 服务人数
     */
    private Integer serviceCount;
    
    /**
     * 随访次数
     */
    private Integer followupCount;
    
    /**
     * 上门次数
     */
    private Integer visitCount;
    
    /**
     * 问题与困难
     */
    private String problems;
    
    /**
     * 明日计划
     */
    private String nextPlan;
    
    /**
     * 备注
     */
    private String remark;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 随访人员姓名（关联查询）
     */
    @TableField(exist = false)
    private String workerName;
}
