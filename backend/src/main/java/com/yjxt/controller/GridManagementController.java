package com.yjxt.controller;

import com.yjxt.common.Result;
import com.yjxt.entity.GridCommunity;
import com.yjxt.entity.WorkerGridScope;
import com.yjxt.service.GridManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 网格精细化管理控制器
 * 支持社区→小区→楼栋三级；网格员管理多个小网格；负载统计
 */
@RestController
@RequestMapping("/grid-management")
@RequiredArgsConstructor
public class GridManagementController {

    private final GridManagementService gridManagementService;

    /** 获取完整三级树 */
    @GetMapping("/tree")
    public Result<List<GridCommunity>> tree() {
        return Result.success(gridManagementService.getCommunityTree());
    }

    /** 获取指定父节点下的子节点 */
    @GetMapping("/children")
    public Result<List<GridCommunity>> children(@RequestParam Long parentId) {
        return Result.success(gridManagementService.getChildren(parentId));
    }

    /**
     * 为网格员分配多个小网格（覆盖写）
     * body: { "smallGridIds": [1, 2, 3] }
     */
    @PutMapping("/worker/{workerId}/scopes")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> assignScopes(@PathVariable Long workerId,
                                      @RequestBody Map<String, List<Long>> body) {
        List<Long> smallGridIds = body.get("smallGridIds");
        gridManagementService.assignGridScopes(workerId, smallGridIds);
        return Result.success();
    }

    /** 查询网格员负责的小网格列表 */
    @GetMapping("/worker/{workerId}/scopes")
    public Result<List<WorkerGridScope>> getWorkerScopes(@PathVariable Long workerId) {
        return Result.success(gridManagementService.getWorkerGridScopes(workerId));
    }

    /** 小网格随访负载统计 */
    @GetMapping("/load-stats")
    public Result<List<Map<String, Object>>> loadStats(@RequestParam Long communityId) {
        return Result.success(gridManagementService.getGridLoadStats(communityId));
    }
}
