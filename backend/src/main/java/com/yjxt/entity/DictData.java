package com.yjxt.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yjxt.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 数据字典实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dict_data")
public class DictData extends BaseEntity {

    /**
     * 字典类型
     */
    private String dictType;

    /**
     * 字典标签
     */
    private String dictLabel;

    /**
     * 字典值
     */
    private String dictValue;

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

    // ========== 树形结构字段（兼容旧版，v5 schema 不含这些列） ==========

    @TableField(exist = false)
    private Long parentId;

    @TableField(exist = false)
    private String dictCode;

    @TableField(exist = false)
    private Integer level;

    @TableField(exist = false)
    private String cssClass;

    @TableField(exist = false)
    private List<DictData> children;

    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }
}
