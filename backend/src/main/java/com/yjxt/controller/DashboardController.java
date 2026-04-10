package com.yjxt.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yjxt.common.Result;
import com.yjxt.dto.DashboardVO;
import com.yjxt.entity.*;
import com.yjxt.mapper.*;
import com.yjxt.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 统计看板控制器
 */
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final GridWorkerMapper gridWorkerMapper;
    private final GridReportMapper gridReportMapper;
    private final AlertEventMapper alertEventMapper;
    private final FollowupTaskMapper followupTaskMapper;
    
    /**
     * 获取统计数据
     */
    @GetMapping
    public Result<DashboardVO> getDashboard() {
        String role = SecurityUtils.getCurrentRole();
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 获取当前用户的网格员信息
        GridWorker currentWorker = gridWorkerMapper.selectByUserId(userId);
        
        DashboardVO vo = new DashboardVO();
        
        if ("grid_admin".equals(role) || "admin".equals(role)) {
            // 社区级管理员或系统管理员：全社区统计
            Long communityId = currentWorker != null ? currentWorker.getCommunityId() : null;
            fillAdminDashboard(vo, communityId);
        } else if ("grid_worker".equals(role)) {
            // 小区级网格员：只统计自己负责的
            if (currentWorker != null) {
                fillWorkerDashboard(vo, currentWorker.getId(), userId);
            }
        }
        
        return Result.success(vo);
    }
    
    /**
     * 填充管理员统计数据
     */
    private void fillAdminDashboard(DashboardVO vo, Long communityId) {
        // 老年人总数
        LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
        elderlyWrapper.eq(communityId != null, ElderlyInfo::getCommunityId, communityId)
                      .eq(ElderlyInfo::getDeleted, 0)
                      .eq(ElderlyInfo::getStatus, 1);
        Long totalElderly = elderlyInfoMapper.selectCount(elderlyWrapper);
        vo.setTotalElderly(totalElderly);
        
        // 精神障碍患者数
        LambdaQueryWrapper<ElderlyInfo> mentalWrapper = new LambdaQueryWrapper<>();
        mentalWrapper.eq(communityId != null, ElderlyInfo::getCommunityId, communityId)
                     .eq(ElderlyInfo::getPersonType, "mental_disorder")
                     .eq(ElderlyInfo::getDeleted, 0)
                     .eq(ElderlyInfo::getStatus, 1);
        Long mentalCount = elderlyInfoMapper.selectCount(mentalWrapper);
        vo.setMentalDisorderCount(mentalCount);
        
        // 慢性病患者数（通过关联表查询较复杂，这里简化处理）
        vo.setChronicDiseaseCount(totalElderly - mentalCount);
        
        // 待处理上报数
        LambdaQueryWrapper<GridReport> reportWrapper = new LambdaQueryWrapper<>();
        reportWrapper.eq(GridReport::getStatus, 0)
                     .eq(GridReport::getDeleted, 0);
        Long reportCount = gridReportMapper.selectCount(reportWrapper);
        vo.setPendingReportCount(reportCount);
        
        // 预警数
        LambdaQueryWrapper<AlertEvent> alertWrapper = new LambdaQueryWrapper<>();
        alertWrapper.eq(AlertEvent::getStatus, 0)
                    .eq(AlertEvent::getDeleted, 0);
        Long alertCount = alertEventMapper.selectCount(alertWrapper);
        vo.setAlertCount(alertCount);
        
        // 网格员工作负荷
        if (communityId != null) {
            LambdaQueryWrapper<GridWorker> workerWrapper = new LambdaQueryWrapper<>();
            workerWrapper.eq(GridWorker::getCommunityId, communityId)
                         .eq(GridWorker::getWorkerLevel, 2)
                         .eq(GridWorker::getStatus, 1)
                         .eq(GridWorker::getDeleted, 0);
            List<GridWorker> workers = gridWorkerMapper.selectList(workerWrapper);
            
            List<DashboardVO.WorkerLoadVO> loads = new ArrayList<>();
            for (GridWorker worker : workers) {
                DashboardVO.WorkerLoadVO load = new DashboardVO.WorkerLoadVO();
                load.setWorkerId(worker.getId());
                load.setWorkerName(worker.getRealName());
                
                // 统计负责老人数
                LambdaQueryWrapper<ElderlyInfo> countWrapper = new LambdaQueryWrapper<>();
                countWrapper.eq(ElderlyInfo::getGridWorkerId, worker.getId())
                            .eq(ElderlyInfo::getDeleted, 0);
                Long count = elderlyInfoMapper.selectCount(countWrapper);
                load.setElderlyCount(count.intValue());
                
                loads.add(load);
            }
            vo.setWorkerLoads(loads);
        }
    }
    
    /**
     * 填充小区级网格员统计数据
     */
    private void fillWorkerDashboard(DashboardVO vo, Long workerId, Long userId) {
        // 负责老人数
        LambdaQueryWrapper<ElderlyInfo> elderlyWrapper = new LambdaQueryWrapper<>();
        elderlyWrapper.eq(ElderlyInfo::getGridWorkerId, workerId)
                      .eq(ElderlyInfo::getDeleted, 0)
                      .eq(ElderlyInfo::getStatus, 1);
        Long totalElderly = elderlyInfoMapper.selectCount(elderlyWrapper);
        vo.setTotalElderly(totalElderly);
        
        // 精神障碍患者数
        LambdaQueryWrapper<ElderlyInfo> mentalWrapper = new LambdaQueryWrapper<>();
        mentalWrapper.eq(ElderlyInfo::getGridWorkerId, workerId)
                     .eq(ElderlyInfo::getPersonType, "mental_disorder")
                     .eq(ElderlyInfo::getDeleted, 0)
                     .eq(ElderlyInfo::getStatus, 1);
        Long mentalCount = elderlyInfoMapper.selectCount(mentalWrapper);
        vo.setMentalDisorderCount(mentalCount);
        
        // 慢性病患者数
        vo.setChronicDiseaseCount(totalElderly - mentalCount);
        
        // 我的上报数
        LambdaQueryWrapper<GridReport> reportWrapper = new LambdaQueryWrapper<>();
        reportWrapper.eq(GridReport::getReportWorkerId, workerId)
                     .eq(GridReport::getDeleted, 0);
        Long myReportCount = gridReportMapper.selectCount(reportWrapper);
        vo.setMyReportCount(myReportCount);
        
        // 待随访数
        LambdaQueryWrapper<FollowupTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(FollowupTask::getWorkerId, userId)
                   .eq(FollowupTask::getStatus, 0)
                   .eq(FollowupTask::getDeleted, 0);
        Long pendingFollowup = followupTaskMapper.selectCount(taskWrapper);
        vo.setPendingFollowupCount(pendingFollowup);
    }
}
