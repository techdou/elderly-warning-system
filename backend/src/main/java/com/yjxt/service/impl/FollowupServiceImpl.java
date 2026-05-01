package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.FollowupRecord;
import com.yjxt.entity.FollowupTask;
import com.yjxt.entity.WorkLog;
import com.yjxt.entity.HomeService;
import com.yjxt.mapper.FollowupRecordMapper;
import com.yjxt.mapper.FollowupTaskMapper;
import com.yjxt.mapper.WorkLogMapper;
import com.yjxt.mapper.HomeServiceMapper;
import com.yjxt.mapper.ElderlyInfoMapper;
import com.yjxt.mapper.SysUserMapper;
import com.yjxt.service.FollowupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 随访服务实现
 */
@Service
@RequiredArgsConstructor
public class FollowupServiceImpl implements FollowupService {
    
    private final FollowupTaskMapper taskMapper;
    private final FollowupRecordMapper recordMapper;
    private final WorkLogMapper workLogMapper;
    private final HomeServiceMapper homeServiceMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final SysUserMapper sysUserMapper;
    
    // ========== 随访任务相关 ==========
    
    @Override
    public Page<FollowupTask> getTaskPage(Page<FollowupTask> page, Long workerId, Long elderlyId, Integer status, Integer taskType) {
        LambdaQueryWrapper<FollowupTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(workerId != null, FollowupTask::getWorkerId, workerId)
               .eq(elderlyId != null, FollowupTask::getElderlyId, elderlyId)
               .eq(status != null, FollowupTask::getStatus, status)
               .eq(taskType != null, FollowupTask::getTaskType, taskType)
               .orderByDesc(FollowupTask::getPlanTime);
        Page<FollowupTask> result = taskMapper.selectPage(page, wrapper);

        // 填充老年人姓名和随访人员姓名
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            java.util.Set<Long> elderlyIds = result.getRecords().stream()
                    .map(FollowupTask::getElderlyId)
                    .filter(java.util.Objects::nonNull)
                    .collect(java.util.stream.Collectors.toSet());
            if (!elderlyIds.isEmpty()) {
                java.util.Map<Long, String> elderlyNameMap = elderlyInfoMapper.selectBatchIds(elderlyIds).stream()
                        .collect(java.util.stream.Collectors.toMap(com.yjxt.entity.ElderlyInfo::getId, com.yjxt.entity.ElderlyInfo::getName));
                result.getRecords().forEach(task -> task.setElderlyName(elderlyNameMap.get(task.getElderlyId())));
            }

            java.util.Set<Long> workerIds = result.getRecords().stream()
                    .map(FollowupTask::getWorkerId)
                    .filter(java.util.Objects::nonNull)
                    .collect(java.util.stream.Collectors.toSet());
            if (!workerIds.isEmpty()) {
                java.util.Map<Long, String> workerNameMap = sysUserMapper.selectBatchIds(workerIds).stream()
                        .collect(java.util.stream.Collectors.toMap(com.yjxt.entity.SysUser::getId, com.yjxt.entity.SysUser::getRealName));
                result.getRecords().forEach(task -> task.setWorkerName(workerNameMap.get(task.getWorkerId())));
            }
        }

        return result;
    }
    
    @Override
    public FollowupTask getTaskById(Long id) {
        return taskMapper.selectById(id);
    }
    
    @Override
    public void addTask(FollowupTask task) {
        task.setStatus(0); // 待执行
        if (task.getPriority() == null) {
            task.setPriority(1);
        }
        if (task.getTaskScene() == null || task.getTaskScene().isBlank()) {
            task.setTaskScene("normal");
        }
        if (task.getWorkerId() == null) {
            throw new RuntimeException("随访人员ID(workerId)不能为空");
        }
        taskMapper.insert(task);
    }
    
    @Override
    public void updateTask(FollowupTask task) {
        taskMapper.updateById(task);
    }
    
    @Override
    public void startTask(Long taskId) {
        FollowupTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (task.getStatus() != 0) {
            throw new RuntimeException("只有待执行的任务才能开始");
        }
        task.setStatus(1); // 执行中
        taskMapper.updateById(task);
    }
    
    @Override
    @Transactional
    public void completeTask(Long taskId, FollowupRecord record) {
        FollowupTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (task.getStatus() == 2 || task.getStatus() == 3) {
            throw new RuntimeException("任务已完成或已取消");
        }
        
        // 更新任务状态
        task.setStatus(2); // 已完成
        task.setActualTime(LocalDateTime.now());
        taskMapper.updateById(task);
        
        // 保存随访记录
        if (record != null) {
            record.setTaskId(taskId);
            record.setElderlyId(task.getElderlyId());
            record.setWorkerId(task.getWorkerId());
            record.setFollowupTime(LocalDateTime.now());
            if (record.getFollowupMethod() == null) {
                record.setFollowupMethod(2); // 默认上门随访
            }
            recordMapper.insert(record);
        }
    }
    
    @Override
    public void cancelTask(Long taskId, String reason) {
        FollowupTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (task.getStatus() == 2) {
            throw new RuntimeException("已完成的任务不能取消");
        }
        task.setStatus(3); // 已取消
        task.setCompleteRemark(reason);
        taskMapper.updateById(task);
    }
    
    // ========== 随访记录相关 ==========
    
    @Override
    public Page<FollowupRecord> getRecordPage(Page<FollowupRecord> page, Long workerId, Long elderlyId, Integer followupMethod) {
        LambdaQueryWrapper<FollowupRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(workerId != null, FollowupRecord::getWorkerId, workerId)
               .eq(elderlyId != null, FollowupRecord::getElderlyId, elderlyId)
               .eq(followupMethod != null, FollowupRecord::getFollowupMethod, followupMethod)
               .orderByDesc(FollowupRecord::getFollowupTime);
        return recordMapper.selectPage(page, wrapper);
    }
    
    @Override
    public FollowupRecord getRecordById(Long id) {
        return recordMapper.selectById(id);
    }
    
    @Override
    public void addRecord(FollowupRecord record) {
        if (record.getFollowupTime() == null) {
            record.setFollowupTime(LocalDateTime.now());
        }
        recordMapper.insert(record);
    }
    
    // ========== 工作统计相关 ==========
    
    @Override
    public Map<String, Object> getWorkStatistics(Long workerId, String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计任务数
        Integer pendingCount = taskMapper.countByWorkerIdAndStatus(workerId, 0);
        Integer inProgressCount = taskMapper.countByWorkerIdAndStatus(workerId, 1);
        Integer completedCount = taskMapper.countByWorkerIdAndStatus(workerId, 2);
        Integer cancelledCount = taskMapper.countByWorkerIdAndStatus(workerId, 3);
        
        stats.put("pendingCount", pendingCount);
        stats.put("inProgressCount", inProgressCount);
        stats.put("completedCount", completedCount);
        stats.put("cancelledCount", cancelledCount);
        stats.put("totalCount", pendingCount + inProgressCount + completedCount + cancelledCount);
        
        // 统计随访次数
        Integer followupCount = recordMapper.countByWorkerIdAndTimeRange(workerId, startDate, endDate);
        stats.put("followupCount", followupCount);
        
        // 计算完成率
        int total = pendingCount + inProgressCount + completedCount;
        double completionRate = total > 0 ? (double) completedCount / total * 100 : 0;
        stats.put("completionRate", Math.round(completionRate * 100) / 100.0);
        
        return stats;
    }
    
    // ========== 工作日志相关 ==========
    
    @Override
    public Page<WorkLog> getWorkLogPage(Page<WorkLog> page, Long workerId, String startDate, String endDate, Integer logType) {
        LambdaQueryWrapper<WorkLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(workerId != null, WorkLog::getWorkerId, workerId)
               .eq(logType != null, WorkLog::getLogType, logType)
               .ge(StringUtils.hasText(startDate), WorkLog::getLogDate, startDate)
               .le(StringUtils.hasText(endDate), WorkLog::getLogDate, endDate)
               .orderByDesc(WorkLog::getLogDate)
               .orderByDesc(WorkLog::getCreateTime);
        return workLogMapper.selectPage(page, wrapper);
    }
    
    @Override
    public WorkLog getWorkLogById(Long id) {
        return workLogMapper.selectById(id);
    }
    
    @Override
    public void addWorkLog(WorkLog workLog) {
        if (workLog.getLogDate() == null) {
            workLog.setLogDate(LocalDate.now());
        }
        workLogMapper.insert(workLog);
    }
    
    @Override
    public void updateWorkLog(WorkLog workLog) {
        workLogMapper.updateById(workLog);
    }
    
    @Override
    public void deleteWorkLog(Long id) {
        workLogMapper.deleteById(id);
    }
    
    // ========== 上门服务相关 ==========
    
    @Override
    public Page<HomeService> getHomeServicePage(Page<HomeService> page, Long workerId, Long elderlyId,
                                                  String elderlyName, Integer serviceType, Integer status) {
        IPage<HomeService> result = homeServiceMapper.selectHomeServicePage(page, workerId, elderlyId, elderlyName, serviceType, status);
        return (Page<HomeService>) result;
    }
    
    @Override
    public HomeService getHomeServiceById(Long id) {
        return homeServiceMapper.selectDetailById(id);
    }
    
    @Override
    public void addHomeService(HomeService homeService) {
        homeService.setStatus(0); // 待服务
        if (homeService.getPriority() == null) {
            homeService.setPriority(1); // 默认普通优先级
        }
        homeServiceMapper.insert(homeService);
    }
    
    @Override
    public void startHomeService(Long id) {
        HomeService service = homeServiceMapper.selectById(id);
        if (service == null) {
            throw new RuntimeException("上门服务不存在");
        }
        if (service.getStatus() != 0) {
            throw new RuntimeException("只有待服务状态的服务才能开始");
        }
        service.setStatus(1); // 进行中
        service.setStartTime(LocalDateTime.now());
        homeServiceMapper.updateById(service);
    }
    
    @Override
    @Transactional
    public void completeHomeService(Long id, HomeService result) {
        HomeService service = homeServiceMapper.selectById(id);
        if (service == null) {
            throw new RuntimeException("上门服务不存在");
        }
        if (service.getStatus() == 2 || service.getStatus() == 3) {
            throw new RuntimeException("服务已完成或已取消");
        }
        
        // 更新服务信息
        service.setStatus(2); // 已完成
        service.setEndTime(LocalDateTime.now());
        if (result != null) {
            service.setServiceContent(result.getServiceContent());
            service.setServiceResult(result.getServiceResult());
            service.setElderlyCondition(result.getElderlyCondition());
            service.setProblems(result.getProblems());
            service.setSuggestions(result.getSuggestions());
            service.setImages(result.getImages());
            service.setRemark(result.getRemark());
        }
        
        // 计算服务时长
        if (service.getStartTime() != null) {
            long minutes = java.time.Duration.between(service.getStartTime(), service.getEndTime()).toMinutes();
            service.setDuration((int) minutes);
        }
        
        homeServiceMapper.updateById(service);
    }
    
    @Override
    public void cancelHomeService(Long id, String reason) {
        HomeService service = homeServiceMapper.selectById(id);
        if (service == null) {
            throw new RuntimeException("上门服务不存在");
        }
        if (service.getStatus() == 2) {
            throw new RuntimeException("已完成的服务不能取消");
        }
        service.setStatus(3); // 已取消
        service.setCancelReason(reason);
        homeServiceMapper.updateById(service);
    }
}
