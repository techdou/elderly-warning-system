package com.yjxt.controller;

import com.yjxt.common.Result;
import com.yjxt.entity.DictData;
import com.yjxt.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据字典控制器
 */
@RestController
@RequestMapping("/dict")
@RequiredArgsConstructor
public class DictController {
    
    private final DictService dictService;
    
    /**
     * 获取字典树形结构
     */
    @GetMapping("/tree")
    @PreAuthorize("hasRole('admin')")
    public Result<List<DictData>> tree() {
        List<DictData> tree = dictService.getDictTree();
        return Result.success(tree);
    }
    
    /**
     * 根据字典类型获取字典数据
     */
    @GetMapping("/type/{dictType}")
    public Result<List<DictData>> getByType(@PathVariable String dictType) {
        List<DictData> list = dictService.getDictByType(dictType);
        return Result.success(list);
    }
    
    /**
     * 获取字典详情
     */
    @GetMapping("/{id}")
    public Result<DictData> getById(@PathVariable Long id) {
        DictData dict = dictService.getDictById(id);
        return Result.success(dict);
    }
    
    /**
     * 新增字典
     */
    @PostMapping
    @PreAuthorize("hasRole('admin')")
    public Result<Void> add(@RequestBody DictData dict) {
        dictService.addDict(dict);
        return Result.success();
    }
    
    /**
     * 修改字典
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> update(@PathVariable Long id, @RequestBody DictData dict) {
        dict.setId(id);
        dictService.updateDict(dict);
        return Result.success();
    }
    
    /**
     * 删除字典
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> delete(@PathVariable Long id) {
        dictService.deleteDict(id);
        return Result.success();
    }
}
