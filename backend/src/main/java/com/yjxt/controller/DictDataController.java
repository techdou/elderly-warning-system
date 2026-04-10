package com.yjxt.controller;

import com.yjxt.common.Result;
import com.yjxt.entity.DictData;
import com.yjxt.mapper.DictDataMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据字典控制器
 * 提供前端下拉框等场景的字典数据查询
 */
@RestController
@RequestMapping("/dict")
@RequiredArgsConstructor
public class DictDataController {

    private final DictDataMapper dictDataMapper;

    /**
     * 根据字典类型查询字典数据列表
     * 示例：GET /dict/data/mental_disease_type
     */
    @GetMapping("/data/{dictType}")
    public Result<List<DictData>> getByType(@PathVariable String dictType) {
        List<DictData> list = dictDataMapper.selectByDictType(dictType);
        return Result.success(list);
    }

    /**
     * 查询所有字典类型列表
     * 示例：GET /dict/types
     */
    @GetMapping("/types")
    public Result<List<String>> getTypes() {
        List<String> types = dictDataMapper.selectAllDictTypes();
        return Result.success(types);
    }
}
