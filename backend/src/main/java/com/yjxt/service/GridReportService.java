package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.entity.GridReport;

public interface GridReportService {
    
    /**
     * 创建上报
     */
    void createReport(GridReport report);
    
    /**
     * 处理上报
     */
    void handleReport(Long reportId, Long handlerId, Integer status, String handleResult);
    
    /**
     * 获取上报详情
     */
    GridReport getReportById(Long id);
    
    /**
     * 获取我发起的上报列表
     */
    Page<GridReport> getMyReports(Page<GridReport> page, Long workerId);
    
    /**
     * 获取待处理的上报列表（社区管理员用）
     */
    Page<GridReport> getPendingReports(Page<GridReport> page, Long communityId);
    
    /**
     * 获取所有上报列表（管理员用）
     */
    Page<GridReport> getAllReports(Page<GridReport> page, Integer status);
}
