package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

/**
 * 上门服务实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("home_service")
@JsonIgnoreProperties(ignoreUnknown = true)
public class HomeService extends BaseEntity {
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 随访人员ID
     */
    private Long workerId;
    
    /**
     * 服务类型（1-健康检查，2-用药指导，3-康复训练，4-心理疏导，5-生活照料，6-其他）
     */
    private Integer serviceType;
    
    /**
     * 服务来源（1-系统派单，2-人工创建，3-预警触发，4-医生建议）
     */
    private Integer serviceSource;
    
    /**
     * 关联预警ID
     */
    private Long alertId;
    
    /**
     * 关联随访任务ID
     */
    private Long taskId;
    
    /**
     * 计划服务时间
     */
    @JsonAlias("scheduledTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime planTime;
    
    /**
     * 实际开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;
    
    /**
     * 实际结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;
    
    /**
     * 服务地址
     */
    @JsonAlias("address")
    private String serviceAddress;
    
    /**
     * 状态（0-待服务，1-进行中，2-已完成，3-已取消）
     */
    private Integer status;
    
    /**
     * 服务描述/计划
     */
    private String description;
    
    /**
     * 服务内容记录
     */
    private String serviceContent;
    
    /**
     * 服务结果
     */
    private String serviceResult;
    
    /**
     * 老年人状态评估
     */
    private String elderlyCondition;
    
    /**
     * 发现的问题
     */
    private String problems;
    
    /**
     * 后续建议
     */
    private String suggestions;
    
    /**
     * 服务时长（分钟）
     */
    private Integer duration;
    
    /**
     * 优先级（1-普通，2-重要，3-紧急）
     */
    private Integer priority;
    
    /**
     * 取消原因
     */
    private String cancelReason;
    
    /**
     * 服务影像URL（JSON数组）
     */
    private String images;
    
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
    
    /**
     * 老年人电话（关联查询）
     */
    @TableField(exist = false)
    private String elderlyPhone;
}
