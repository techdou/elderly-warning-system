package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 网格员实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("grid_worker")
public class GridWorker extends BaseEntity {
    
    /**
     * 关联用户ID
     */
    private Long userId;
    
    /**
     * 所属社区ID
     */
    private Long communityId;
    
    /**
     * 工号
     */
    private String workerNo;
    
    /**
     * 负责区域描述
     */
    private String workArea;
    
    /**
     * 入职日期
     */
    private LocalDate entryDate;
    
    /**
     * 资质证书
     */
    private String qualification;
    
    /**
     * 网格员级别（1-社区级管理员，2-小区级网格员）
     */
    private Integer workerLevel;
    
    /**
     * 状态（0-离职，1-在职）
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
    
    // ========== 非数据库字段 ==========
    
    /**
     * 用户名（关联查询）
     */
    @TableField(exist = false)
    private String username;
    
    /**
     * 真实姓名（关联查询）
     */
    @TableField(exist = false)
    private String realName;
    
    /**
     * 手机号（关联查询）
     */
    @TableField(exist = false)
    private String phone;
    
    /**
     * 社区名称（关联查询）
     */
    @TableField(exist = false)
    private String communityName;
    
    /**
     * 管辖老人数（统计）
     */
    @TableField(exist = false)
    private Integer elderlyCount;
}
