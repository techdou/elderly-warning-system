package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 社区网格实体（树形结构）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("grid_community")
public class GridCommunity extends BaseEntity {
    
    /**
     * 父级ID
     */
    private Long parentId;
    
    /**
     * 社区名称
     */
    private String name;
    
    /**
     * 社区编码
     */
    private String code;
    
    /**
     * 层级（1-省/市，2-区/县，3-街道，4-社区，5-网格）
     */
    private Integer level;
    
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
     * 状态（0-禁用，1-启用）
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
    
    // ========== 树形结构字段 ==========
    
    /**
     * 子节点列表
     */
    @TableField(exist = false)
    private List<GridCommunity> children;
    
    /**
     * 是否有子节点
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }
}
