package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.MedDrug;
import com.yjxt.service.MedDrugService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 药品管理控制器
 */
@RestController
@RequestMapping("/drug")
@RequiredArgsConstructor
public class MedDrugController {

    private final MedDrugService medDrugService;

    /**
     * 分页查询药品列表
     */
    @GetMapping("/list")
    public Result<PageResult<MedDrug>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String drugCategory,
            @RequestParam(required = false) Integer status) {
        Page<MedDrug> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<MedDrug> result = medDrugService.getPage(page, keyword, drugCategory, status);
        return Result.success(PageResult.of(result));
    }

    /**
     * 获取所有在售药品（供处方选品）
     */
    @GetMapping("/available")
    public Result<List<MedDrug>> getAvailable() {
        return Result.success(medDrugService.getAllAvailable());
    }

    /**
     * 获取药品详情
     */
    @GetMapping("/{id}")
    public Result<MedDrug> getById(@PathVariable Long id) {
        return Result.success(medDrugService.getById(id));
    }

    /**
     * 新增药品
     */
    @PostMapping
    public Result<Void> create(@RequestBody MedDrug drug) {
        medDrugService.add(drug);
        return Result.success();
    }

    /**
     * 修改药品
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody MedDrug drug) {
        drug.setId(id);
        medDrugService.update(drug);
        return Result.success();
    }

    /**
     * 删除药品
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        medDrugService.delete(id);
        return Result.success();
    }

    /**
     * 修改上下架状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        Integer status = (Integer) data.get("status");
        medDrugService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 库存调整
     */
    @PutMapping("/{id}/stock")
    public Result<Void> adjustStock(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        Integer delta = (Integer) data.get("delta");
        String reason = (String) data.get("reason");
        medDrugService.adjustStock(id, delta, reason);
        return Result.success();
    }
}
