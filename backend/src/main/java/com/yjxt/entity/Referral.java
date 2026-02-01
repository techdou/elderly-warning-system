package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 转诊实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("referral")
public class Referral extends BaseEntity {
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 转诊医生ID
     */
    private Long doctorId;
    
    /**
     * 关联预警ID
     */
    private Long alertId;
    
    /**
     * 转诊类型（1-门诊转诊，2-急诊转诊，3-住院转诊）
     */
    private Integer referralType;
    
    /**
     * 转诊医院
     */
    private String targetHospital;
    
    /**
     * 转诊科室
     */
    private String targetDepartment;
    
    /**
     * 接诊医生
     */
    private String targetDoctor;
    
    /**
     * 转诊原因
     */
    private String referralReason;
    
    /**
     * 初步诊断
     */
    private String diagnosis;
    
    /**
     * 紧急程度（1-一般，2-较急，3-紧急）
     */
    private Integer urgencyLevel;
    
    /**
     * 转诊时间
     */
    private LocalDateTime referralTime;
    
    /**
     * 预计就诊时间
     */
    private LocalDateTime expectedTime;
    
    /**
     * 状态（0-待转诊，1-已转诊，2-已接诊，3-已完成，4-已取消）
     */
    private Integer status;
    
    /**
     * 转诊结果
     */
    private String result;
    
    /**
     * 反馈信息
     */
    private String feedback;
    
    /**
     * 完成时间
     */
    private LocalDateTime completeTime;
    
    /**
     * 取消原因
     */
    private String cancelReason;
    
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
     * 医生姓名（关联查询）
     */
    @TableField(exist = false)
    private String doctorName;
}
