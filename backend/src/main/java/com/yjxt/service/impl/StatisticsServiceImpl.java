package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yjxt.entity.*;
import com.yjxt.mapper.*;
import com.yjxt.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计服务实现
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {
    
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final SysUserMapper sysUserMapper;
    private final GridWorkerMapper gridWorkerMapper;
    private final AlertEventMapper alertEventMapper;
    private final FollowupTaskMapper followupTaskMapper;
    private final FollowupRecordMapper followupRecordMapper;
    private final HealthRecordMapper healthRecordMapper;
    private final ConsultationMapper consultationMapper;
    private final FamilyBindingMapper familyBindingMapper;
    private final MedicalOrderMapper medicalOrderMapper;
    
    @Override
    public Map<String, Object> getAdminDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 老年人总数
        LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
        elderlyWrapper.eq(ElderlyInfo::getDeleted, 0);
        Long elderlyCount = elderlyInfoMapper.selectCount(elderlyWrapper);
        stats.put("elderlyCount", elderlyCount);
        
        // 随访人员数量
        LambdaQueryWrapper<SysUser> workerWrapper = new LambdaQueryWrapper<>();
        workerWrapper.eq(SysUser::getRoleCode, "followup")
                     .eq(SysUser::getStatus, 1)
                     .eq(SysUser::getDeleted, 0);
        Long workerCount = sysUserMapper.selectCount(workerWrapper);
        stats.put("workerCount", workerCount);
        
        // 待处理预警数量
        LambdaQueryWrapper<AlertEvent> alertWrapper = new LambdaQueryWrapper<>();
        alertWrapper.eq(AlertEvent::getStatus, 0)
                    .eq(AlertEvent::getDeleted, 0);
        Long alertCount = alertEventMapper.selectCount(alertWrapper);
        stats.put("alertCount", alertCount);
        
        // 今日任务数量
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        LambdaQueryWrapper<FollowupTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.ge(FollowupTask::getPlanTime, todayStart)
                   .le(FollowupTask::getPlanTime, todayEnd)
                   .eq(FollowupTask::getDeleted, 0);
        Long taskCount = followupTaskMapper.selectCount(taskWrapper);
        stats.put("taskCount", taskCount);
        
        // 医生数量
        LambdaQueryWrapper<SysUser> doctorWrapper = new LambdaQueryWrapper<>();
        doctorWrapper.eq(SysUser::getRoleCode, "doctor")
                     .eq(SysUser::getStatus, 1)
                     .eq(SysUser::getDeleted, 0);
        Long doctorCount = sysUserMapper.selectCount(doctorWrapper);
        stats.put("doctorCount", doctorCount);
        
        // 本月新增老年人
        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);
        LambdaQueryWrapper<ElderlyInfo> monthElderlyWrapper = new LambdaQueryWrapper<>();
        monthElderlyWrapper.ge(ElderlyInfo::getCreateTime, monthStart)
                           .eq(ElderlyInfo::getDeleted, 0);
        Long monthElderlyCount = elderlyInfoMapper.selectCount(monthElderlyWrapper);
        stats.put("monthElderlyCount", monthElderlyCount);
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getDoctorDashboardStats(Long doctorId, String timeRange) {
        Map<String, Object> stats = new HashMap<>();
        
        // 患者数量（有诊疗记录的老年人）
        LambdaQueryWrapper<ElderlyInfo> patientWrapper = new LambdaQueryWrapper<>();
        patientWrapper.eq(ElderlyInfo::getDeleted, 0);
        Long patientCount = elderlyInfoMapper.selectCount(patientWrapper);
        stats.put("patientCount", patientCount);
        
        // 高风险患者数量
        LambdaQueryWrapper<AlertEvent> highRiskWrapper = new LambdaQueryWrapper<>();
        highRiskWrapper.eq(AlertEvent::getRiskLevel, "high")
                       .in(AlertEvent::getStatus, 0, 1)
                       .eq(AlertEvent::getDeleted, 0);
        Long highRiskCount = alertEventMapper.selectCount(highRiskWrapper);
        stats.put("highRiskCount", highRiskCount);
        
        // 问诊数量
        LambdaQueryWrapper<Consultation> consultWrapper = new LambdaQueryWrapper<>();
        if (doctorId != null) {
            consultWrapper.eq(Consultation::getDoctorId, doctorId);
        }
        consultWrapper.eq(Consultation::getDeleted, 0);
        Long consultCount = consultationMapper.selectCount(consultWrapper);
        stats.put("consultCount", consultCount);
        
        // 今日医嘱数量
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LambdaQueryWrapper<MedicalOrder> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.ge(MedicalOrder::getCreateTime, todayStart)
                    .eq(MedicalOrder::getDeleted, 0);
        if (doctorId != null) {
            orderWrapper.eq(MedicalOrder::getDoctorId, doctorId);
        }
        Long todayOrder = medicalOrderMapper.selectCount(orderWrapper);
        stats.put("todayOrder", todayOrder);
        
        // 待处理预警
        LambdaQueryWrapper<AlertEvent> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(AlertEvent::getStatus, 0)
                      .eq(AlertEvent::getRiskLevel, "high")
                      .eq(AlertEvent::getDeleted, 0);
        Long pendingAlertCount = alertEventMapper.selectCount(pendingWrapper);
        stats.put("pendingAlertCount", pendingAlertCount);
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getFollowupDashboardStats(Long workerId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取网格员信息
        Long gridWorkerId = null;
        if (workerId != null) {
            LambdaQueryWrapper<GridWorker> gwWrapper = new LambdaQueryWrapper<>();
            gwWrapper.eq(GridWorker::getUserId, workerId)
                     .eq(GridWorker::getDeleted, 0)
                     .last("LIMIT 1");
            GridWorker worker = gridWorkerMapper.selectOne(gwWrapper);
            if (worker != null) {
                gridWorkerId = worker.getId();
            }
        }
        
        // 管理老年人数量
        LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
        elderlyWrapper.eq(ElderlyInfo::getDeleted, 0);
        if (gridWorkerId != null) {
            elderlyWrapper.eq(ElderlyInfo::getGridWorkerId, gridWorkerId);
        }
        Long elderlyCount = elderlyInfoMapper.selectCount(elderlyWrapper);
        stats.put("elderlyCount", elderlyCount);
        
        // 今日任务数量
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        LambdaQueryWrapper<FollowupTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.ge(FollowupTask::getPlanTime, todayStart)
                   .le(FollowupTask::getPlanTime, todayEnd)
                   .eq(FollowupTask::getDeleted, 0);
        if (workerId != null) {
            taskWrapper.eq(FollowupTask::getWorkerId, workerId);
        }
        Long todayTask = followupTaskMapper.selectCount(taskWrapper);
        stats.put("todayTask", todayTask);
        
        // 待处理预警数量
        LambdaQueryWrapper<AlertEvent> alertWrapper = new LambdaQueryWrapper<>();
        alertWrapper.eq(AlertEvent::getStatus, 0)
                    .eq(AlertEvent::getDeleted, 0);
        Long alertCount = alertEventMapper.selectCount(alertWrapper);
        stats.put("alertCount", alertCount);
        
        // 本月任务完成率
        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);
        LambdaQueryWrapper<FollowupTask> monthTaskWrapper = new LambdaQueryWrapper<>();
        monthTaskWrapper.ge(FollowupTask::getPlanTime, monthStart)
                        .eq(FollowupTask::getDeleted, 0);
        if (workerId != null) {
            monthTaskWrapper.eq(FollowupTask::getWorkerId, workerId);
        }
        Long monthTotal = followupTaskMapper.selectCount(monthTaskWrapper);
        
        monthTaskWrapper.eq(FollowupTask::getStatus, 2); // 已完成
        Long monthCompleted = followupTaskMapper.selectCount(monthTaskWrapper);
        
        double completedRate = monthTotal > 0 ? (monthCompleted * 100.0 / monthTotal) : 0;
        stats.put("completedRate", Math.round(completedRate * 10) / 10.0);
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getFamilyDashboardStats(Long familyUserId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 绑定的老年人数量
        LambdaQueryWrapper<FamilyBinding> bindingWrapper = new LambdaQueryWrapper<>();
        bindingWrapper.eq(FamilyBinding::getStatus, 1)
                      .eq(FamilyBinding::getDeleted, 0);
        if (familyUserId != null) {
            bindingWrapper.eq(FamilyBinding::getFamilyUserId, familyUserId);
        }
        Long elderlyCount = familyBindingMapper.selectCount(bindingWrapper);
        stats.put("elderlyCount", elderlyCount);
        
        // 获取绑定的老年人ID列表
        List<FamilyBinding> bindings = familyBindingMapper.selectList(bindingWrapper);
        List<Long> elderlyIds = bindings.stream()
                .map(FamilyBinding::getElderlyId)
                .distinct()
                .toList();
        
        // 健康记录数量
        Long recordCount = 0L;
        if (!elderlyIds.isEmpty()) {
            LambdaQueryWrapper<HealthRecord> recordWrapper = new LambdaQueryWrapper<>();
            recordWrapper.in(HealthRecord::getElderlyId, elderlyIds)
                         .eq(HealthRecord::getDeleted, 0);
            recordCount = healthRecordMapper.selectCount(recordWrapper);
        }
        stats.put("recordCount", recordCount);
        
        // 待处理预警数量
        Long alertCount = 0L;
        if (!elderlyIds.isEmpty()) {
            LambdaQueryWrapper<AlertEvent> alertWrapper = new LambdaQueryWrapper<>();
            alertWrapper.in(AlertEvent::getElderlyId, elderlyIds)
                        .in(AlertEvent::getStatus, 0, 1)
                        .eq(AlertEvent::getDeleted, 0);
            alertCount = alertEventMapper.selectCount(alertWrapper);
        }
        stats.put("alertCount", alertCount);
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getSystemOverview(String timeRange) {
        Map<String, Object> stats = new HashMap<>();
        
        // 老年人总数
        LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
        elderlyWrapper.eq(ElderlyInfo::getDeleted, 0);
        Long elderlyCount = elderlyInfoMapper.selectCount(elderlyWrapper);
        stats.put("elderlyCount", elderlyCount);
        
        // 随访人员数量
        LambdaQueryWrapper<SysUser> workerWrapper = new LambdaQueryWrapper<>();
        workerWrapper.eq(SysUser::getRoleCode, "followup")
                     .eq(SysUser::getStatus, 1)
                     .eq(SysUser::getDeleted, 0);
        Long workerCount = sysUserMapper.selectCount(workerWrapper);
        stats.put("workerCount", workerCount);
        
        // 随访记录数量
        LambdaQueryWrapper<FollowupRecord> followupWrapper = new LambdaQueryWrapper<>();
        followupWrapper.eq(FollowupRecord::getDeleted, 0);
        Long followupCount = followupRecordMapper.selectCount(followupWrapper);
        stats.put("followupCount", followupCount);
        
        // 预警总数
        LambdaQueryWrapper<AlertEvent> alertWrapper = new LambdaQueryWrapper<>();
        alertWrapper.eq(AlertEvent::getDeleted, 0);
        Long alertCount = alertEventMapper.selectCount(alertWrapper);
        stats.put("alertCount", alertCount);
        
        // 预警处理率
        LambdaQueryWrapper<AlertEvent> handledWrapper = new LambdaQueryWrapper<>();
        handledWrapper.in(AlertEvent::getStatus, 2, 3)
                      .eq(AlertEvent::getDeleted, 0);
        Long handledCount = alertEventMapper.selectCount(handledWrapper);
        double handleRate = alertCount > 0 ? (handledCount * 100.0 / alertCount) : 0;
        stats.put("handleRate", Math.round(handleRate * 10) / 10.0);
        
        // 问诊数量
        LambdaQueryWrapper<Consultation> consultWrapper = new LambdaQueryWrapper<>();
        consultWrapper.eq(Consultation::getDeleted, 0);
        Long consultCount = consultationMapper.selectCount(consultWrapper);
        stats.put("consultCount", consultCount);
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getAlertStatistics(String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<AlertEvent> baseWrapper = new LambdaQueryWrapper<>();
        baseWrapper.eq(AlertEvent::getDeleted, 0);
        
        // 预警总数
        Long totalCount = alertEventMapper.selectCount(baseWrapper);
        stats.put("totalCount", totalCount);
        
        // 按风险等级统计
        LambdaQueryWrapper<AlertEvent> highWrapper = new LambdaQueryWrapper<>();
        highWrapper.eq(AlertEvent::getRiskLevel, "high").eq(AlertEvent::getDeleted, 0);
        stats.put("highRiskCount", alertEventMapper.selectCount(highWrapper));
        
        LambdaQueryWrapper<AlertEvent> mediumWrapper = new LambdaQueryWrapper<>();
        mediumWrapper.eq(AlertEvent::getRiskLevel, "medium").eq(AlertEvent::getDeleted, 0);
        stats.put("mediumRiskCount", alertEventMapper.selectCount(mediumWrapper));
        
        LambdaQueryWrapper<AlertEvent> lowWrapper = new LambdaQueryWrapper<>();
        lowWrapper.eq(AlertEvent::getRiskLevel, "low").eq(AlertEvent::getDeleted, 0);
        stats.put("lowRiskCount", alertEventMapper.selectCount(lowWrapper));
        
        // 按状态统计
        LambdaQueryWrapper<AlertEvent> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(AlertEvent::getStatus, 0).eq(AlertEvent::getDeleted, 0);
        stats.put("pendingCount", alertEventMapper.selectCount(pendingWrapper));
        
        LambdaQueryWrapper<AlertEvent> processingWrapper = new LambdaQueryWrapper<>();
        processingWrapper.eq(AlertEvent::getStatus, 1).eq(AlertEvent::getDeleted, 0);
        stats.put("processingCount", alertEventMapper.selectCount(processingWrapper));
        
        LambdaQueryWrapper<AlertEvent> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.in(AlertEvent::getStatus, 2, 3).eq(AlertEvent::getDeleted, 0);
        stats.put("completedCount", alertEventMapper.selectCount(completedWrapper));
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getFollowupStatistics(String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        // 随访任务统计
        LambdaQueryWrapper<FollowupTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(FollowupTask::getDeleted, 0);
        Long taskTotal = followupTaskMapper.selectCount(taskWrapper);
        stats.put("taskTotal", taskTotal);
        
        // 已完成任务
        LambdaQueryWrapper<FollowupTask> completedWrapper = new LambdaQueryWrapper<>();
        completedWrapper.eq(FollowupTask::getStatus, 2).eq(FollowupTask::getDeleted, 0);
        Long completedCount = followupTaskMapper.selectCount(completedWrapper);
        stats.put("completedCount", completedCount);
        
        // 随访记录数量
        LambdaQueryWrapper<FollowupRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(FollowupRecord::getDeleted, 0);
        Long recordCount = followupRecordMapper.selectCount(recordWrapper);
        stats.put("recordCount", recordCount);
        
        // 任务完成率
        double completedRate = taskTotal > 0 ? (completedCount * 100.0 / taskTotal) : 0;
        stats.put("completedRate", Math.round(completedRate * 10) / 10.0);
        
        // 按随访方式统计
        LambdaQueryWrapper<FollowupRecord> phoneWrapper = new LambdaQueryWrapper<>();
        phoneWrapper.eq(FollowupRecord::getFollowupMethod, 1).eq(FollowupRecord::getDeleted, 0);
        stats.put("phoneCount", followupRecordMapper.selectCount(phoneWrapper));
        
        LambdaQueryWrapper<FollowupRecord> visitWrapper = new LambdaQueryWrapper<>();
        visitWrapper.eq(FollowupRecord::getFollowupMethod, 2).eq(FollowupRecord::getDeleted, 0);
        stats.put("visitCount", followupRecordMapper.selectCount(visitWrapper));
        
        LambdaQueryWrapper<FollowupRecord> videoWrapper = new LambdaQueryWrapper<>();
        videoWrapper.eq(FollowupRecord::getFollowupMethod, 3).eq(FollowupRecord::getDeleted, 0);
        stats.put("videoCount", followupRecordMapper.selectCount(videoWrapper));
        
        return stats;
    }
}
