package com.yjxt.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.*;
import com.yjxt.mapper.*;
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
    
    /**
     * 获取网格员列表（分页）
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('admin')")
    public Result<PageResult<GridWorker>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) Integer status) {
        Page<GridWorker> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        LambdaQueryWrapper<GridWorker> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(communityId != null, GridWorker::getCommunityId, communityId)
               .eq(status != null, GridWorker::getStatus, status)
               .orderByDesc(GridWorker::getCreateTime);
        Page<GridWorker> result = gridWorkerMapper.selectPage(page, wrapper);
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
        
        // 查询该网格员负责的老年人
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ElderlyInfo::getGridWorkerId, worker.getUserId())
               .eq(ElderlyInfo::getStatus, 1) // 在管状态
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
        
        // 负责的老年人数量
        LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
        elderlyWrapper.eq(ElderlyInfo::getGridWorkerId, id)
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
}
