package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 家属绑定实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("family_binding")
public class FamilyBinding extends BaseEntity {
    
    /**
     * 家属用户ID
     */
    private Long familyUserId;
    
    /**
     * 老年人ID
     */
    private Long elderlyId;
    
    /**
     * 关系（子女、配偶、亲属等）
     */
    private String relationship;
    
    /**
     * 是否主要联系人（0-否，1-是）
     */
    private Integer isPrimary;
    
    /**
     * 绑定时间
     */
    private LocalDateTime bindtime;
    
    /**
     * 状态（0-解绑，1-绑定中）
     */
    private Integer status;
    
    /**
     * 授权确认状态（0-待确认，1-已确认，2-已拒绝）
     */
    private Integer authStatus;
    
    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 代填报权限（0-无，1-有）
     */
    private Integer canFillReport;

    /**
     * 接收预警权限（0-无，1-有）
     */
    private Integer canReceiveAlert;

    /**
     * 查看医嘱权限（0-无，1-有）
     */
    private Integer canViewMedicalOrder;
    
    /**
     * 备注
     */
    private String remark;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 家属姓名（关联查询）
     */
    @TableField(exist = false)
    private String familyName;
    
    /**
     * 家属手机号（关联查询）
     */
    @TableField(exist = false)
    private String familyPhone;
    
    /**
     * 老年人姓名（关联查询）
     */
    @TableField(exist = false)
    private String elderlyName;
}
