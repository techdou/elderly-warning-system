package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.entity.GridReport;
import com.yjxt.entity.GridWorker;
import com.yjxt.mapper.ElderlyInfoMapper;
import com.yjxt.mapper.GridReportMapper;
import com.yjxt.mapper.GridWorkerMapper;
import com.yjxt.service.GridReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GridReportServiceImpl implements GridReportService {
    
    private final GridReportMapper gridReportMapper;
    private final GridWorkerMapper gridWorkerMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    
    @Override
    @Transactional
    public void createReport(GridReport report) {
        if (report.getStatus() == null) {
            report.setStatus(0); // 待处理
        }
        gridReportMapper.insert(report);
    }
    
    @Override
    @Transactional
    public void handleReport(Long reportId, Long handlerId, Integer status, String handleResult) {
        GridReport report = gridReportMapper.selectById(reportId);
        if (report == null) {
            throw new RuntimeException("上报记录不存在");
        }
        report.setStatus(status);
        report.setHandlerId(handlerId);
        report.setHandleResult(handleResult);
        report.setHandleTime(LocalDateTime.now());
        gridReportMapper.updateById(report);
    }
    
    @Override
    public GridReport getReportById(Long id) {
        GridReport report = gridReportMapper.selectById(id);
        if (report != null) {
            fillReportExtraInfo(report);
        }
        return report;
    }
    
    @Override
    public Page<GridReport> getMyReports(Page<GridReport> page, Long workerId) {
        LambdaQueryWrapper<GridReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GridReport::getReportWorkerId, workerId)
               .eq(GridReport::getDeleted, 0)
               .orderByDesc(GridReport::getCreateTime);
        Page<GridReport> result = gridReportMapper.selectPage(page, wrapper);
        fillReportsExtraInfo(result.getRecords());
        return result;
    }
    
    @Override
    public Page<GridReport> getPendingReports(Page<GridReport> page, Long communityId) {
        // 查询该社区下所有小区级网格员的上报
        LambdaQueryWrapper<GridWorker> workerWrapper = new LambdaQueryWrapper<>();
        workerWrapper.eq(GridWorker::getCommunityId, communityId)
                     .eq(GridWorker::getWorkerLevel, 2)
                     .eq(GridWorker::getDeleted, 0);
        List<GridWorker> workers = gridWorkerMapper.selectList(workerWrapper);
        
        if (workers.isEmpty()) {
            return new Page<>();
        }
        
        List<Long> workerIds = workers.stream().map(GridWorker::getId).toList();
        
        LambdaQueryWrapper<GridReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(GridReport::getReportWorkerId, workerIds)
               .in(GridReport::getStatus, 0, 1) // 待处理和处理中
               .eq(GridReport::getDeleted, 0)
               .orderByAsc(GridReport::getUrgencyLevel)
               .orderByDesc(GridReport::getCreateTime);
        Page<GridReport> result = gridReportMapper.selectPage(page, wrapper);
        fillReportsExtraInfo(result.getRecords());
        return result;
    }
    
    @Override
    public Page<GridReport> getAllReports(Page<GridReport> page, Integer status) {
        LambdaQueryWrapper<GridReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, GridReport::getStatus, status)
               .eq(GridReport::getDeleted, 0)
               .orderByDesc(GridReport::getCreateTime);
        Page<GridReport> result = gridReportMapper.selectPage(page, wrapper);
        fillReportsExtraInfo(result.getRecords());
        return result;
    }
    
    private void fillReportsExtraInfo(List<GridReport> reports) {
        for (GridReport report : reports) {
            fillReportExtraInfo(report);
        }
    }
    
    private void fillReportExtraInfo(GridReport report) {
        // 填充老年人姓名
        if (report.getElderlyId() != null) {
            ElderlyInfo elderly = elderlyInfoMapper.selectById(report.getElderlyId());
            if (elderly != null) {
                report.setElderlyName(elderly.getName());
            }
        }
        
        // 填充上报网格员姓名
        if (report.getReportWorkerId() != null) {
            GridWorker worker = gridWorkerMapper.selectById(report.getReportWorkerId());
            if (worker != null) {
                report.setReportWorkerName(worker.getRealName());
            }
        }
        
        // 填充处理人姓名
        if (report.getHandlerId() != null) {
            GridWorker handler = gridWorkerMapper.selectById(report.getHandlerId());
            if (handler != null) {
                report.setHandlerName(handler.getRealName());
            }
        }
    }
}
