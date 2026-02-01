package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 数据字典实体（树形结构）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dict_data")
public class DictData extends BaseEntity {
    
    /**
     * 父级ID
     */
    private Long parentId;
    
    /**
     * 字典类型
     */
    private String dictType;
    
    /**
     * 字典编码
     */
    private String dictCode;
    
    /**
     * 字典值
     */
    private String dictValue;
    
    /**
     * 字典标签
     */
    private String dictLabel;
    
    /**
     * 层级
     */
    private Integer level;
    
    /**
     * 排序号
     */
    private Integer sortOrder;
    
    /**
     * CSS类名
     */
    private String cssClass;
    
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
    private List<DictData> children;
    
    /**
     * 是否有子节点
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }
}
