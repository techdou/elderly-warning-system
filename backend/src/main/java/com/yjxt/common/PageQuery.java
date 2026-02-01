package com.yjxt.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

/**
 * 分页查询参数
 */
@Data
public class PageQuery {
    
    /**
     * 当前页码，默认1
     */
    private Integer current = 1;
    
    /**
     * 每页数量，默认10
     */
    private Integer size = 10;
    
    /**
     * 排序字段
     */
    private String orderBy;
    
    /**
     * 是否升序
     */
    private Boolean asc = true;
    
    /**
     * 转换为 MyBatis Plus 分页对象
     */
    public <T> Page<T> toPage() {
        return new Page<>(current, size);
    }
}
