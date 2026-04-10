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
import com.yjxt.service.GridScopeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GridScopeServiceImpl implements GridScopeService {

    private final WorkerGridScopeMapper workerGridScopeMapper;
    private final GridCommunityMapper gridCommunityMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final FollowupTaskMapper followupTaskMapper;

    @Override
    public List<WorkerGridScope> getWorkerScopes(Long workerId) {
        List<WorkerGridScope> scopes = workerGridScopeMapper.selectActiveByWorkerId(workerId);
        for (WorkerGridScope scope : scopes) {
            GridCommunity community = gridCommunityMapper.selectById(scope.getSmallGridId());
            if (community != null) {
                scope.setSmallGridName(community.getName());
            }
        }
        return scopes;
    }

    @Override
    @Transactional
    public void replaceWorkerScopes(Long workerId, List<WorkerGridScope> scopes) {
        LambdaQueryWrapper<WorkerGridScope> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkerGridScope::getWorkerId, workerId);
        workerGridScopeMapper.delete(wrapper);

        if (scopes == null || scopes.isEmpty()) {
            return;
        }

        for (WorkerGridScope scope : scopes) {
            scope.setWorkerId(workerId);
            if (scope.getStatus() == null) {
                scope.setStatus(1);
            }
            if (scope.getPrimaryFlag() == null) {
                scope.setPrimaryFlag(0);
            }
            workerGridScopeMapper.insert(scope);
        }
    }

    @Override
    public List<Map<String, Object>> getSmallGridWorkload(Long communityId) {
        LambdaQueryWrapper<GridCommunity> gridWrapper = new LambdaQueryWrapper<>();
        gridWrapper.eq(GridCommunity::getDeleted, 0)
                .eq(communityId != null, GridCommunity::getParentId, communityId)
                .orderByAsc(GridCommunity::getSortOrder);

        List<GridCommunity> smallGrids = gridCommunityMapper.selectList(gridWrapper);
        List<Map<String, Object>> result = new ArrayList<>();

        for (GridCommunity grid : smallGrids) {
            Map<String, Object> item = new HashMap<>();
            item.put("smallGridId", grid.getId());
            item.put("smallGridName", grid.getName());

            LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
            elderlyWrapper.eq(ElderlyInfo::getSmallGridId, grid.getId());
            long elderlyCount = elderlyInfoMapper.selectCount(elderlyWrapper);
            item.put("elderlyCount", elderlyCount);

            LambdaQueryWrapper<FollowupTask> taskWrapper = new LambdaQueryWrapper<>();
            taskWrapper.eq(FollowupTask::getStatus, 0)
                    .inSql(FollowupTask::getElderlyId,
                            "SELECT id FROM elderly_info WHERE small_grid_id = " + grid.getId() + " AND deleted = 0");
            long pendingTaskCount = followupTaskMapper.selectCount(taskWrapper);
            item.put("pendingTaskCount", pendingTaskCount);

            result.add(item);
        }

        return result;
    }
}
