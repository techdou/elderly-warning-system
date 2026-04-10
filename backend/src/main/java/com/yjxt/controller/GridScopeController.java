package com.yjxt.controller;

import com.yjxt.common.Result;
import com.yjxt.entity.WorkerGridScope;
import com.yjxt.service.GridScopeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/grid-scope")
@RequiredArgsConstructor
public class GridScopeController {

    private final GridScopeService gridScopeService;

    @GetMapping("/worker/{workerId}")
    public Result<List<WorkerGridScope>> getWorkerScopes(@PathVariable Long workerId) {
        return Result.success(gridScopeService.getWorkerScopes(workerId));
    }

    @PutMapping("/worker/{workerId}")
    public Result<Void> replaceWorkerScopes(@PathVariable Long workerId,
                                            @RequestBody List<WorkerGridScope> scopes) {
        gridScopeService.replaceWorkerScopes(workerId, scopes);
        return Result.success();
    }

    @GetMapping("/workload/small-grid")
    public Result<List<Map<String, Object>>> getSmallGridWorkload(@RequestParam(required = false) Long communityId) {
        return Result.success(gridScopeService.getSmallGridWorkload(communityId));
    }
}
