package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.AlertRule;
import com.yjxt.entity.DiseaseType;
import com.yjxt.mapper.AlertRuleMapper;
import com.yjxt.service.DiseaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 慢性病类型控制器
 */
@RestController
@RequestMapping("/disease")
@RequiredArgsConstructor
public class DiseaseController {
    
    private final DiseaseService diseaseService;
    private final AlertRuleMapper alertRuleMapper;
    
    /**
     * 获取慢性病类型树形结构
     */
    @GetMapping("/tree")
    public Result<List<DiseaseType>> getTree() {
        List<DiseaseType> tree = diseaseService.getDiseaseTree();
        return Result.success(tree);
    }
    
    /**
     * 获取慢性病类型分页列表
     */
    @GetMapping("/list")
    public Result<PageResult<DiseaseType>> getList(
            PageQuery pageQuery,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer level) {
        Page<DiseaseType> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<DiseaseType> result = diseaseService.getDiseasePage(page, name, level);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取慢性病类型详情
     */
    @GetMapping("/{id}")
    public Result<DiseaseType> getDetail(@PathVariable Long id) {
        DiseaseType disease = diseaseService.getDiseaseById(id);
        return Result.success(disease);
    }
    
    /**
     * 新增慢性病类型
     */
    @PostMapping
    @PreAuthorize("hasRole('admin')")
    public Result<Void> add(@RequestBody DiseaseType disease) {
        diseaseService.addDisease(disease);
        return Result.success();
    }
    
    /**
     * 修改慢性病类型
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> update(@PathVariable Long id, @RequestBody DiseaseType disease) {
        disease.setId(id);
        diseaseService.updateDisease(disease);
        return Result.success();
    }
    
    /**
     * 删除慢性病类型
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> delete(@PathVariable Long id) {
        diseaseService.deleteDisease(id);
        return Result.success();
    }
    
    /**
     * 获取子类型列表
     */
    @GetMapping("/children/{parentId}")
    public Result<List<DiseaseType>> getChildren(@PathVariable Long parentId) {
        List<DiseaseType> children = diseaseService.getChildren(parentId);
        return Result.success(children);
    }
    
    /**
     * 获取疾病关联的预警规则
     */
    @GetMapping("/{diseaseId}/alert-rules")
    public Result<List<AlertRule>> getAlertRules(@PathVariable Long diseaseId) {
        List<AlertRule> rules = alertRuleMapper.selectByDiseaseTypeId(diseaseId);
        return Result.success(rules);
    }
}
