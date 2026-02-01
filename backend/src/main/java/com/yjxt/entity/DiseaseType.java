package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 慢性病类型实体（树形结构）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("disease_type")
public class DiseaseType extends BaseEntity {
    
    /**
     * 父级ID
     */
    private Long parentId;
    
    /**
     * 疾病名称
     */
    private String name;
    
    /**
     * 疾病编码
     */
    private String code;
    
    /**
     * 层级
     */
    private Integer level;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 排序号
     */
    private Integer sortOrder;
    
    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;
    
    // ========== 树形结构字段 ==========
    
    /**
     * 子节点列表
     */
    @TableField(exist = false)
    private List<DiseaseType> children;
    
    /**
     * 是否有子节点
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }
}
