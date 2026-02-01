package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.DiseaseType;
import com.yjxt.mapper.DiseaseTypeMapper;
import com.yjxt.service.DiseaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 慢性病类型服务实现
 */
@Service
@RequiredArgsConstructor
public class DiseaseServiceImpl implements DiseaseService {
    
    private final DiseaseTypeMapper diseaseTypeMapper;
    
    @Override
    public List<DiseaseType> getDiseaseTree() {
        // 获取所有启用的慢性病类型
        LambdaQueryWrapper<DiseaseType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DiseaseType::getStatus, 1)
               .orderByAsc(DiseaseType::getSortOrder);
        List<DiseaseType> allDiseases = diseaseTypeMapper.selectList(wrapper);
        
        // 构建树形结构
        return buildTree(allDiseases);
    }
    
    private List<DiseaseType> buildTree(List<DiseaseType> diseases) {
        Map<Long, List<DiseaseType>> groupByParent = diseases.stream()
                .collect(Collectors.groupingBy(DiseaseType::getParentId));
        
        // 设置每个节点的子节点
        diseases.forEach(disease -> {
            List<DiseaseType> children = groupByParent.get(disease.getId());
            disease.setChildren(children != null ? children : new ArrayList<>());
        });
        
        // 返回根节点列表
        return groupByParent.getOrDefault(0L, new ArrayList<>());
    }
    
    @Override
    public Page<DiseaseType> getDiseasePage(Page<DiseaseType> page, String name, Integer level) {
        LambdaQueryWrapper<DiseaseType> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, DiseaseType::getName, name)
               .eq(level != null, DiseaseType::getLevel, level)
               .orderByAsc(DiseaseType::getSortOrder);
        return diseaseTypeMapper.selectPage(page, wrapper);
    }
    
    @Override
    public DiseaseType getDiseaseById(Long id) {
        return diseaseTypeMapper.selectById(id);
    }
    
    @Override
    public void addDisease(DiseaseType disease) {
        // 设置层级
        if (disease.getParentId() != null && disease.getParentId() > 0) {
            DiseaseType parent = diseaseTypeMapper.selectById(disease.getParentId());
            if (parent != null) {
                disease.setLevel(parent.getLevel() + 1);
            }
        } else {
            disease.setParentId(0L);
            disease.setLevel(1);
        }
        if (disease.getStatus() == null) {
            disease.setStatus(1);
        }
        diseaseTypeMapper.insert(disease);
    }
    
    @Override
    public void updateDisease(DiseaseType disease) {
        diseaseTypeMapper.updateById(disease);
    }
    
    @Override
    public void deleteDisease(Long id) {
        // 检查是否有子类型
        List<DiseaseType> children = diseaseTypeMapper.selectByParentId(id);
        if (children != null && !children.isEmpty()) {
            throw new RuntimeException("存在子类型，无法删除");
        }
        diseaseTypeMapper.deleteById(id);
    }
    
    @Override
    public List<DiseaseType> getChildren(Long parentId) {
        return diseaseTypeMapper.selectByParentId(parentId);
    }
}
