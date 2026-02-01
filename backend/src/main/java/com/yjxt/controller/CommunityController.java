package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.GridCommunity;
import com.yjxt.entity.GridWorker;
import com.yjxt.service.CommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 社区网格控制器
 */
@RestController
@RequestMapping("/community")
@RequiredArgsConstructor
public class CommunityController {
    
    private final CommunityService communityService;
    
    // ========== 社区相关 ==========
    
    /**
     * 获取社区树形结构
     */
    @GetMapping("/tree")
    public Result<List<GridCommunity>> tree() {
        List<GridCommunity> tree = communityService.getCommunityTree();
        return Result.success(tree);
    }
    
    /**
     * 获取社区列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<GridCommunity>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer level) {
        Page<GridCommunity> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<GridCommunity> result = communityService.getCommunityPage(page, name, level);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取社区详情
     */
    @GetMapping("/{id}")
    public Result<GridCommunity> getById(@PathVariable Long id) {
        GridCommunity community = communityService.getCommunityById(id);
        return Result.success(community);
    }
    
    /**
     * 新增社区
     */
    @PostMapping
    @PreAuthorize("hasRole('admin')")
    public Result<Void> add(@RequestBody GridCommunity community) {
        communityService.addCommunity(community);
        return Result.success();
    }
    
    /**
     * 修改社区
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> update(@PathVariable Long id, @RequestBody GridCommunity community) {
        community.setId(id);
        communityService.updateCommunity(community);
        return Result.success();
    }
    
    /**
     * 删除社区
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> delete(@PathVariable Long id) {
        communityService.deleteCommunity(id);
        return Result.success();
    }
    
    // ========== 网格员相关 ==========
    
    /**
     * 获取网格员列表
     */
    @GetMapping("/worker/list")
    public Result<PageResult<GridWorker>> workerList(
            PageQuery pageQuery,
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) Integer status) {
        Page<GridWorker> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<GridWorker> result = communityService.getWorkerPage(page, communityId, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取网格员详情
     */
    @GetMapping("/worker/{id}")
    public Result<GridWorker> getWorkerById(@PathVariable Long id) {
        GridWorker worker = communityService.getWorkerById(id);
        return Result.success(worker);
    }
    
    /**
     * 新增网格员
     */
    @PostMapping("/worker")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> addWorker(@RequestBody GridWorker worker) {
        communityService.addWorker(worker);
        return Result.success();
    }
    
    /**
     * 修改网格员
     */
    @PutMapping("/worker/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> updateWorker(@PathVariable Long id, @RequestBody GridWorker worker) {
        worker.setId(id);
        communityService.updateWorker(worker);
        return Result.success();
    }
    
    /**
     * 删除网格员
     */
    @DeleteMapping("/worker/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> deleteWorker(@PathVariable Long id) {
        communityService.deleteWorker(id);
        return Result.success();
    }
    
    /**
     * 分配网格员到社区
     */
    @PostMapping("/worker/{workerId}/assign")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> assignWorker(@PathVariable Long workerId, @RequestBody Map<String, Long> params) {
        Long communityId = params.get("communityId");
        communityService.assignWorkerToCommunity(workerId, communityId);
        return Result.success();
    }
}
