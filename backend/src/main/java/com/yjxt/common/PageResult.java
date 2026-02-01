package com.yjxt.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页结果
 */
@Data
@NoArgsConstructor
public class PageResult<T> {
    
    private List<T> records;
    private Long total;
    private Long size;
    private Long current;
    private Long pages;
    
    public PageResult(IPage<T> page) {
        this.records = page.getRecords();
        this.total = page.getTotal();
        this.size = page.getSize();
        this.current = page.getCurrent();
        this.pages = page.getPages();
    }
    
    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(page);
    }
    
    /**
     * 返回空的分页结果
     */
    public static <T> PageResult<T> empty() {
        PageResult<T> result = new PageResult<>();
        result.setRecords(List.of());
        result.setTotal(0L);
        result.setSize(10L);
        result.setCurrent(1L);
        result.setPages(0L);
        return result;
    }
}
