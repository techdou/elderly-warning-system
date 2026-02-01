package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yjxt.entity.DictData;
import com.yjxt.mapper.DictDataMapper;
import com.yjxt.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据字典服务实现
 */
@Service
@RequiredArgsConstructor
public class DictServiceImpl implements DictService {
    
    private final DictDataMapper dictDataMapper;
    
    @Override
    public List<DictData> getDictTree() {
        // 获取所有字典数据
        LambdaQueryWrapper<DictData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictData::getStatus, 1)
               .orderByAsc(DictData::getSortOrder);
        List<DictData> allDicts = dictDataMapper.selectList(wrapper);
        
        // 构建树形结构
        return buildTree(allDicts);
    }
    
    private List<DictData> buildTree(List<DictData> dicts) {
        Map<Long, List<DictData>> groupByParent = dicts.stream()
                .collect(Collectors.groupingBy(DictData::getParentId));
        
        // 设置每个节点的子节点
        dicts.forEach(dict -> {
            List<DictData> children = groupByParent.get(dict.getId());
            dict.setChildren(children != null ? children : new ArrayList<>());
        });
        
        // 返回根节点列表
        return groupByParent.getOrDefault(0L, new ArrayList<>());
    }
    
    @Override
    public List<DictData> getDictByType(String dictType) {
        return dictDataMapper.selectByDictType(dictType);
    }
    
    @Override
    public DictData getDictById(Long id) {
        return dictDataMapper.selectById(id);
    }
    
    @Override
    public void addDict(DictData dict) {
        if (dict.getParentId() == null) {
            dict.setParentId(0L);
            dict.setLevel(1);
        } else if (dict.getParentId() > 0) {
            DictData parent = dictDataMapper.selectById(dict.getParentId());
            if (parent != null) {
                dict.setLevel(parent.getLevel() + 1);
            }
        }
        if (dict.getStatus() == null) {
            dict.setStatus(1);
        }
        dictDataMapper.insert(dict);
    }
    
    @Override
    public void updateDict(DictData dict) {
        dictDataMapper.updateById(dict);
    }
    
    @Override
    public void deleteDict(Long id) {
        // 检查是否有子字典
        List<DictData> children = dictDataMapper.selectByParentId(id);
        if (children != null && !children.isEmpty()) {
            throw new RuntimeException("存在子字典，无法删除");
        }
        dictDataMapper.deleteById(id);
    }
}
