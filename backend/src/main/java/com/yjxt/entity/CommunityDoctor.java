package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 社区医生关联实体
 * 建立社区与签约医生的关联关系，用于问诊自动分配
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("community_doctor")
public class CommunityDoctor extends BaseEntity {
    
    /**
     * 社区ID（关联grid_community）
     */
    private Long communityId;
    
    /**
     * 医生用户ID（关联sys_user）
     */
    private Long doctorUserId;
    
    /**
     * 是否主责医生（0-否，1-是）
     */
    private Integer isPrimary;
    
    /**
     * 擅长领域
     */
    private String specialty;
    
    /**
     * 服务开始日期
     */
    private LocalDate serviceStartDate;
    
    /**
     * 状态（0-停止服务，1-服务中）
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
    
    // ========== 关联查询字段 ==========
    
    /**
     * 社区名称
     */
    @TableField(exist = false)
    private String communityName;
    
    /**
     * 医生姓名
     */
    @TableField(exist = false)
    private String doctorName;
    
    /**
     * 医生电话
     */
    @TableField(exist = false)
    private String doctorPhone;
}
