package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.DiseaseType;

import java.util.List;

/**
 * 慢性病类型服务接口
 */
public interface DiseaseService {
    
    /**
     * 获取慢性病类型树形结构
     */
    List<DiseaseType> getDiseaseTree();
    
    /**
     * 获取慢性病类型分页列表
     */
    Page<DiseaseType> getDiseasePage(Page<DiseaseType> page, String name, Integer level);
    
    /**
     * 获取慢性病类型详情
     */
    DiseaseType getDiseaseById(Long id);
    
    /**
     * 新增慢性病类型
     */
    void addDisease(DiseaseType disease);
    
    /**
     * 修改慢性病类型
     */
    void updateDisease(DiseaseType disease);
    
    /**
     * 删除慢性病类型
     */
    void deleteDisease(Long id);
    
    /**
     * 获取子类型列表
     */
    List<DiseaseType> getChildren(Long parentId);
}
