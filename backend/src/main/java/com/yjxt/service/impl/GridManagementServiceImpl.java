package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.entity.FollowupTask;
import com.yjxt.entity.GridCommunity;
import com.yjxt.entity.WorkerGridScope;
import com.yjxt.mapper.ElderlyInfoMapper;
import com.yjxt.mapper.FollowupTaskMapper;
import com.yjxt.mapper.GridCommunityMapper;
import com.yjxt.mapper.WorkerGridScopeMapper;
import com.yjxt.service.GridManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.Objects;

/**
 * 网格精细化管理服务实现
 * 社区(level=4) → 小区(level=5) → 楼栋/单元(level=6)
 */
@Service
@RequiredArgsConstructor
public class GridManagementServiceImpl implements GridManagementService {

    private final GridCommunityMapper communityMapper;
    private final WorkerGridScopeMapper workerGridScopeMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final FollowupTaskMapper followupTaskMapper;

    @Override
    public List<GridCommunity> getCommunityTree() {
        LambdaQueryWrapper<GridCommunity> w = new LambdaQueryWrapper<>();
        w.eq(GridCommunity::getStatus, 1)
         .eq(GridCommunity::getDeleted, 0)
         .orderByAsc(GridCommunity::getSortOrder);
        List<GridCommunity> all = communityMapper.selectList(w);
        return buildTree(all, 0L);
    }

    /**
     * 构建树形结构：根据 parentId 递归组装
     */
    private List<GridCommunity> buildTree(List<GridCommunity> all, Long parentId) {
        List<GridCommunity> result = new ArrayList<>();
        for (GridCommunity node : all) {
            if (Objects.equals(node.getParentId(), parentId)) {
                result.add(node);
            }
        }
        return result;
    }

    @Override
    public List<GridCommunity> getChildren(Long parentId) {
        LambdaQueryWrapper<GridCommunity> w = new LambdaQueryWrapper<>();
        w.eq(GridCommunity::getStatus, 1)
         .eq(GridCommunity::getDeleted, 0)
         .eq(GridCommunity::getParentId, parentId)
         .orderByAsc(GridCommunity::getSortOrder);
        return communityMapper.selectList(w);
    }

    @Override
    @Transactional
    public void assignGridScopes(Long workerId, List<Long> smallGridIds) {
        // 清除旧分配
        LambdaQueryWrapper<WorkerGridScope> del = new LambdaQueryWrapper<>();
        del.eq(WorkerGridScope::getWorkerId, workerId);
        List<WorkerGridScope> old = workerGridScopeMapper.selectList(del);
        old.forEach(s -> {
            s.setDeleted(1);
            workerGridScopeMapper.updateById(s);
        });

        if (smallGridIds != null) {
            for (int i = 0; i < smallGridIds.size(); i++) {
                WorkerGridScope scope = new WorkerGridScope();
                scope.setWorkerId(workerId);
                scope.setSmallGridId(smallGridIds.get(i));
                scope.setPrimaryFlag(i == 0 ? 1 : 0);
                scope.setStatus(1);
                workerGridScopeMapper.insert(scope);
            }
        }
    }

    @Override
    public List<WorkerGridScope> getWorkerGridScopes(Long workerId) {
        return workerGridScopeMapper.selectActiveByWorkerId(workerId);
    }

    @Override
    public List<Map<String, Object>> getGridLoadStats(Long communityId) {
        // 查询该社区下的小网格
        List<GridCommunity> smallGrids = getChildren(communityId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (GridCommunity grid : smallGrids) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("gridId", grid.getId());
            stat.put("gridName", grid.getName());

            // 该小网格内老人数
            LambdaQueryWrapper<ElderlyInfo> ew = new LambdaQueryWrapper<>();
            ew.eq(ElderlyInfo::getSmallGridId, grid.getId()).eq(ElderlyInfo::getDeleted, 0);
            long elderlyCount = elderlyInfoMapper.selectCount(ew);
            stat.put("elderlyCount", elderlyCount);

            // 待执行随访任务数（通过老人id关联）
            // 使用子查询简化：先获取该小网格老人ID列表
            List<ElderlyInfo> elderlyList = elderlyInfoMapper.selectList(ew);
            long pendingTasks = 0;
            if (!elderlyList.isEmpty()) {
                List<Long> elderlyIds = elderlyList.stream().map(ElderlyInfo::getId).toList();
                LambdaQueryWrapper<FollowupTask> tw = new LambdaQueryWrapper<>();
                tw.in(FollowupTask::getElderlyId, elderlyIds).eq(FollowupTask::getStatus, 0);
                pendingTasks = followupTaskMapper.selectCount(tw);
            }
            stat.put("pendingTaskCount", pendingTasks);
            result.add(stat);
        }
        return result;
    }
}
