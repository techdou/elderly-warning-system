package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 社区网格实体（扁平结构）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("grid_community")
public class GridCommunity extends BaseEntity {

    /**
     * 父级网格ID
     */
    private Long parentId;
    
    /**
     * 网格名称
     */
    private String name;
    
    /**
     * 网格编码
     */
    private String code;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 负责人姓名
     */
    private String leaderName;
    
    /**
     * 负责人电话
     */
    private String leaderPhone;
    
    /**
     * 排序号
     */
    private Integer sortOrder;
    
    /**
     * 层级（扁平结构默认1）
     */
    private Integer level = 1;
    
    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
}
