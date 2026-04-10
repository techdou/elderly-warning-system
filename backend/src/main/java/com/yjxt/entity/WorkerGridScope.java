package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 网格员小网格分配范围
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("worker_grid_scope")
public class WorkerGridScope extends BaseEntity {

    private Long workerId;

    private Long smallGridId;

    /**
     * 主责标记（0-否，1-是）
     */
    private Integer primaryFlag;

    private Integer status;

    private String remark;

    @TableField(exist = false)
    private String smallGridName;
}
