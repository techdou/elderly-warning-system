package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 系统权限实体（树形结构）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
public class SysPermission extends BaseEntity {
    
    /**
     * 父级ID
     */
    private Long parentId;
    
    /**
     * 权限名称
     */
    private String permName;
    
    /**
     * 权限编码
     */
    private String permCode;
    
    /**
     * 权限类型（1-目录，2-菜单，3-按钮）
     */
    private Integer permType;
    
    /**
     * 路由路径
     */
    private String path;
    
    /**
     * 组件路径
     */
    private String component;
    
    /**
     * 图标
     */
    private String icon;
    
    /**
     * 排序号
     */
    private Integer sortOrder;
    
    /**
     * 是否可见（0-隐藏，1-显示）
     */
    private Integer visible;
    
    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;
    
    // ========== 树形结构字段 ==========
    
    /**
     * 子节点列表
     */
    @TableField(exist = false)
    private List<SysPermission> children;
    
    /**
     * 是否有子节点
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }
}
