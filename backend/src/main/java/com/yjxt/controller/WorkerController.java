package com.yjxt.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.*;
import com.yjxt.mapper.*;
import com.yjxt.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 网格员管理控制器
 */
@RestController
@RequestMapping("/worker")
@RequiredArgsConstructor
public class WorkerController {
    
    private final GridWorkerMapper gridWorkerMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final FollowupTaskMapper followupTaskMapper;
    private final FollowupRecordMapper followupRecordMapper;
    private final AlertEventMapper alertEventMapper;
    private final HomeServiceMapper homeServiceMapper;
    private final SysUserMapper sysUserMapper;
    private final GridCommunityMapper gridCommunityMapper;
    
    /**
     * 获取网格员列表（分页）
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('admin')")
    public Result<PageResult<GridWorker>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) Integer workerLevel,
            @RequestParam(required = false) Integer status) {
        Page<GridWorker> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        LambdaQueryWrapper<GridWorker> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(communityId != null, GridWorker::getCommunityId, communityId)
               .eq(workerLevel != null, GridWorker::getWorkerLevel, workerLevel)
               .eq(status != null, GridWorker::getStatus, status)
               .orderByDesc(GridWorker::getCreateTime);
        Page<GridWorker> result = gridWorkerMapper.selectPage(page, wrapper);
        
        // 填充关联信息
        List<GridWorker> records = result.getRecords();
        if (!records.isEmpty()) {
            // 获取所有用户ID和社区ID
            List<Long> userIds = records.stream().map(GridWorker::getUserId).distinct().collect(Collectors.toList());
            List<Long> communityIds = records.stream().map(GridWorker::getCommunityId).filter(id -> id != null).distinct().collect(Collectors.toList());
            
            // 查询用户信息
            Map<Long, SysUser> userMap = new HashMap<>();
            if (!userIds.isEmpty()) {
                List<SysUser> users = sysUserMapper.selectBatchIds(userIds);
                userMap = users.stream().collect(Collectors.toMap(SysUser::getId, u -> u));
            }
            
            // 查询社区信息
            Map<Long, GridCommunity> communityMap = new HashMap<>();
            if (!communityIds.isEmpty()) {
                List<GridCommunity> communities = gridCommunityMapper.selectBatchIds(communityIds);
                communityMap = communities.stream().collect(Collectors.toMap(GridCommunity::getId, c -> c));
            }
            
            // 填充到记录
            for (GridWorker worker : records) {
                SysUser user = userMap.get(worker.getUserId());
                if (user != null) {
                    worker.setRealName(user.getRealName());
                    worker.setPhone(user.getPhone());
                    worker.setUsername(user.getUsername());
                }
                GridCommunity community = communityMap.get(worker.getCommunityId());
                if (community != null) {
                    worker.setCommunityName(community.getName());
                }
                // 统计管辖老人数（通过 grid_worker_id 或 create_by 关联）
                LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
                elderlyWrapper.and(w -> w.eq(ElderlyInfo::getGridWorkerId, worker.getId())
                                         .or()
                                         .eq(ElderlyInfo::getCreateBy, worker.getUserId()))
                              .eq(ElderlyInfo::getDeleted, 0);
                Long count = elderlyInfoMapper.selectCount(elderlyWrapper);
                worker.setElderlyCount(count.intValue());
            }
        }
        
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取网格员详情
     */
    @GetMapping("/{id}")
    public Result<GridWorker> getById(@PathVariable Long id) {
        GridWorker worker = gridWorkerMapper.selectById(id);
        return Result.success(worker);
    }
    
    /**
     * 新增网格员
     */
    @PostMapping
    @PreAuthorize("hasRole('admin')")
    public Result<Void> add(@RequestBody GridWorker worker) {
        if (worker.getStatus() == null) {
            worker.setStatus(1); // 默认在职
        }
        gridWorkerMapper.insert(worker);
        return Result.success();
    }
    
    /**
     * 修改网格员
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> update(@PathVariable Long id, @RequestBody GridWorker worker) {
        worker.setId(id);
        gridWorkerMapper.updateById(worker);
        return Result.success();
    }
    
    /**
     * 删除网格员
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public Result<Void> delete(@PathVariable Long id) {
        gridWorkerMapper.deleteById(id);
        return Result.success();
    }
    
    /**
     * 获取网格员负责的老年人
     */
    @GetMapping("/{id}/elderly")
    public Result<List<ElderlyInfo>> getWorkerElderly(@PathVariable Long id) {
        // 通过网格员ID查询关联的用户ID
        GridWorker worker = gridWorkerMapper.selectById(id);
        if (worker == null) {
            return Result.error("网格员不存在");
        }
        
        // 查询该网格员负责的老年人（通过 grid_worker_id 或 create_by 关联）
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(ElderlyInfo::getGridWorkerId, worker.getId())
                          .or()
                          .eq(ElderlyInfo::getCreateBy, worker.getUserId()))
               .eq(ElderlyInfo::getStatus, 1) // 在管状态
               .eq(ElderlyInfo::getDeleted, 0)
               .orderByDesc(ElderlyInfo::getCreateTime);
        List<ElderlyInfo> elderlyList = elderlyInfoMapper.selectList(wrapper);
        return Result.success(elderlyList);
    }
    
    /**
     * 获取网格员工作量统计
     */
    @GetMapping("/{id}/stats")
    public Result<Map<String, Object>> getWorkerStats(
            @PathVariable Long id,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        GridWorker worker = gridWorkerMapper.selectById(id);
        if (worker == null) {
            return Result.error("网格员不存在");
        }
        
        Long workerId = worker.getUserId();
        Map<String, Object> stats = new HashMap<>();
        
        // 负责的老年人数量（通过 grid_worker_id 或 create_by 关联）
        LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
        elderlyWrapper.and(w -> w.eq(ElderlyInfo::getGridWorkerId, id)
                                 .or()
                                 .eq(ElderlyInfo::getCreateBy, workerId))
                      .eq(ElderlyInfo::getDeleted, 0);
        Long elderlyCount = elderlyInfoMapper.selectCount(elderlyWrapper);
        stats.put("elderlyCount", elderlyCount);
        
        // 本月随访任务总数
        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);
        LambdaQueryWrapper<FollowupTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(FollowupTask::getWorkerId, workerId)
                   .ge(FollowupTask::getPlanTime, monthStart)
                   .eq(FollowupTask::getDeleted, 0);
        Long taskTotal = followupTaskMapper.selectCount(taskWrapper);
        stats.put("taskTotal", taskTotal);
        
        // 已完成任务数
        taskWrapper.eq(FollowupTask::getStatus, 2);
        Long taskCompleted = followupTaskMapper.selectCount(taskWrapper);
        stats.put("taskCompleted", taskCompleted);
        
        // 任务完成率
        double taskRate = taskTotal > 0 ? (taskCompleted * 100.0 / taskTotal) : 0;
        stats.put("taskCompletedRate", Math.round(taskRate * 10) / 10.0);
        
        // 本月随访记录数
        LambdaQueryWrapper<FollowupRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(FollowupRecord::getWorkerId, workerId)
                     .ge(FollowupRecord::getFollowupTime, monthStart)
                     .eq(FollowupRecord::getDeleted, 0);
        Long followupCount = followupRecordMapper.selectCount(recordWrapper);
        stats.put("followupCount", followupCount);
        
        // 本月上门服务数
        LambdaQueryWrapper<HomeService> serviceWrapper = new LambdaQueryWrapper<>();
        serviceWrapper.eq(HomeService::getWorkerId, workerId)
                      .ge(HomeService::getPlanTime, monthStart)
                      .eq(HomeService::getStatus, 2) // 已完成
                      .eq(HomeService::getDeleted, 0);
        Long homeServiceCount = homeServiceMapper.selectCount(serviceWrapper);
        stats.put("homeServiceCount", homeServiceCount);
        
        // 待处理预警数（与负责的老年人相关）
        List<Long> elderlyIds = elderlyInfoMapper.selectList(elderlyWrapper).stream()
                .map(ElderlyInfo::getId).toList();
        Long alertCount = 0L;
        if (!elderlyIds.isEmpty()) {
            LambdaQueryWrapper<AlertEvent> alertWrapper = new LambdaQueryWrapper<>();
            alertWrapper.in(AlertEvent::getElderlyId, elderlyIds)
                        .eq(AlertEvent::getStatus, 0)
                        .eq(AlertEvent::getDeleted, 0);
            alertCount = alertEventMapper.selectCount(alertWrapper);
        }
        stats.put("pendingAlertCount", alertCount);
        
        return Result.success(stats);
    }
    
    /**
     * 获取可分配的老人列表（未分配网格员的老人 + 当前网格员负责的老人）
     * grid_admin：仅限本社区范围
     */
    @GetMapping("/{id}/assignable-elderly")
    @PreAuthorize("hasAnyRole('admin', 'grid_admin')")
    public Result<Map<String, Object>> getAssignableElderly(@PathVariable Long id) {
        // grid_admin 校验：目标网格员必须在本社区
        String role = SecurityUtils.getCurrentRole();
        Long adminCommunityId = null;
        if ("grid_admin".equals(role)) {
            GridWorker adminWorker = gridWorkerMapper.selectByUserId(SecurityUtils.getCurrentUserId());
            if (adminWorker == null || adminWorker.getCommunityId() == null) {
                return Result.error("未找到社区管理员信息");
            }
            GridWorker targetWorker = gridWorkerMapper.selectById(id);
            if (targetWorker == null || !adminWorker.getCommunityId().equals(targetWorker.getCommunityId())) {
                return Result.error("只能查看本社区网格员的可分配老人");
            }
            adminCommunityId = adminWorker.getCommunityId();
        }

        // 获取未分配网格员的老人（grid_admin 限制在本社区）
        LambdaQueryWrapper<ElderlyInfo> unassignedWrapper = new LambdaQueryWrapper<>();
        unassignedWrapper.isNull(ElderlyInfo::getGridWorkerId)
                         .eq(ElderlyInfo::getDeleted, 0)
                         .eq(ElderlyInfo::getStatus, 1);
        if (adminCommunityId != null) {
            unassignedWrapper.eq(ElderlyInfo::getCommunityId, adminCommunityId);
        }
        List<ElderlyInfo> unassignedList = elderlyInfoMapper.selectList(unassignedWrapper);

        // 获取当前网格员已分配的老人
        LambdaQueryWrapper<ElderlyInfo> assignedWrapper = new LambdaQueryWrapper<>();
        assignedWrapper.eq(ElderlyInfo::getGridWorkerId, id)
                       .eq(ElderlyInfo::getDeleted, 0);
        if (adminCommunityId != null) {
            assignedWrapper.eq(ElderlyInfo::getCommunityId, adminCommunityId);
        }
        List<ElderlyInfo> assignedList = elderlyInfoMapper.selectList(assignedWrapper);
        List<Long> assignedIds = assignedList.stream().map(ElderlyInfo::getId).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("elderlyList", unassignedList);
        result.put("assignedList", assignedList);
        result.put("assignedIds", assignedIds);

        return Result.success(result);
    }

    /**
     * 分配老人给网格员
     * grid_admin：仅限本社区范围
     */
    @PostMapping("/{id}/assign-elderly")
    @PreAuthorize("hasAnyRole('admin', 'grid_admin')")
    public Result<Void> assignElderly(@PathVariable Long id, @RequestBody Map<String, List<Long>> params) {
        List<Long> elderlyIds = params.get("elderlyIds");

        // grid_admin 校验：只能分配本社区的老人给本社区网格员
        String role = SecurityUtils.getCurrentRole();
        if ("grid_admin".equals(role)) {
            GridWorker adminWorker = gridWorkerMapper.selectByUserId(SecurityUtils.getCurrentUserId());
            if (adminWorker == null || adminWorker.getCommunityId() == null) {
                return Result.error("未找到社区管理员信息");
            }
            GridWorker targetWorker = gridWorkerMapper.selectById(id);
            if (targetWorker == null || !adminWorker.getCommunityId().equals(targetWorker.getCommunityId())) {
                return Result.error("只能分配老人给本社区网格员");
            }
            Long communityId = adminWorker.getCommunityId();
            // 校验所有待分配老人都属于本社区
            if (elderlyIds != null && !elderlyIds.isEmpty()) {
                for (Long elderlyId : elderlyIds) {
                    ElderlyInfo elderly = elderlyInfoMapper.selectById(elderlyId);
                    if (elderly == null || !communityId.equals(elderly.getCommunityId())) {
                        return Result.error("只能分配本社区的老人");
                    }
                }
            }
        }

        // 先取消原来分配给该网格员的老人
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ElderlyInfo::getGridWorkerId, id);
        List<ElderlyInfo> oldList = elderlyInfoMapper.selectList(wrapper);
        for (ElderlyInfo elderly : oldList) {
            elderly.setGridWorkerId(null);
            elderlyInfoMapper.updateById(elderly);
        }

        // 分配新的老人
        if (elderlyIds != null && !elderlyIds.isEmpty()) {
            for (Long elderlyId : elderlyIds) {
                ElderlyInfo elderly = elderlyInfoMapper.selectById(elderlyId);
                if (elderly != null) {
                    elderly.setGridWorkerId(id);
                    elderlyInfoMapper.updateById(elderly);
                }
            }
        }

        return Result.success("分配成功", null);
    }
    
    // ========== 社区级管理员：下级网格员管理 ==========
    
    /**
     * 社区级管理员：查看本社区下级网格员列表
     */
    @GetMapping("/sub-workers")
    @PreAuthorize("hasAnyRole('grid_admin', 'admin')")
    public Result<PageResult<GridWorker>> getSubWorkers(PageQuery pageQuery) {
        String role = SecurityUtils.getCurrentRole();
        Long userId = SecurityUtils.getCurrentUserId();
        Page<GridWorker> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        
        LambdaQueryWrapper<GridWorker> wrapper = new LambdaQueryWrapper<>();
        
        if ("grid_admin".equals(role)) {
            // 社区级管理员：只看本社区的小区级网格员
            GridWorker currentWorker = gridWorkerMapper.selectByUserId(userId);
            if (currentWorker == null || currentWorker.getCommunityId() == null) {
                return Result.success(PageResult.of(new Page<>()));
            }
            wrapper.eq(GridWorker::getCommunityId, currentWorker.getCommunityId())
                   .eq(GridWorker::getWorkerLevel, 2); // 小区级网格员
        }
        // admin 角色已经在 list 接口中处理
        
        wrapper.eq(GridWorker::getStatus, 1)
               .eq(GridWorker::getDeleted, 0)
               .orderByDesc(GridWorker::getCreateTime);
        
        Page<GridWorker> result = gridWorkerMapper.selectPage(page, wrapper);
        
        // 填充关联信息
        List<GridWorker> records = result.getRecords();
        if (!records.isEmpty()) {
            List<Long> userIds = records.stream().map(GridWorker::getUserId).distinct().collect(Collectors.toList());
            
            Map<Long, SysUser> userMap = new HashMap<>();
            if (!userIds.isEmpty()) {
                List<SysUser> users = sysUserMapper.selectBatchIds(userIds);
                userMap = users.stream().collect(Collectors.toMap(SysUser::getId, u -> u));
            }
            
            for (GridWorker worker : records) {
                SysUser user = userMap.get(worker.getUserId());
                if (user != null) {
                    worker.setRealName(user.getRealName());
                    worker.setPhone(user.getPhone());
                    worker.setUsername(user.getUsername());
                }
                // 统计管辖老人数
                LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
                elderlyWrapper.eq(ElderlyInfo::getGridWorkerId, worker.getId())
                              .eq(ElderlyInfo::getDeleted, 0);
                Long count = elderlyInfoMapper.selectCount(elderlyWrapper);
                worker.setElderlyCount(count.intValue());
            }
        }
        
        return Result.success(PageResult.of(result));
    }
}
