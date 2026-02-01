package com.yjxt.service;

import com.yjxt.entity.DictData;

import java.util.List;

/**
 * 数据字典服务接口
 */
public interface DictService {
    
    /**
     * 获取字典树形结构
     */
    List<DictData> getDictTree();
    
    /**
     * 根据字典类型获取字典数据
     */
    List<DictData> getDictByType(String dictType);
    
    /**
     * 获取字典详情
     */
    DictData getDictById(Long id);
    
    /**
     * 新增字典
     */
    void addDict(DictData dict);
    
    /**
     * 修改字典
     */
    void updateDict(DictData dict);
    
    /**
     * 删除字典
     */
    void deleteDict(Long id);
}
