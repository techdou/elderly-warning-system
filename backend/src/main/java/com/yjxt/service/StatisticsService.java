package com.yjxt.service;

import java.util.Map;

/**
 * 统计服务接口
 */
public interface StatisticsService {
    
    /**
     * 获取管理员首页统计数据
     */
    Map<String, Object> getAdminDashboardStats();
    
    /**
     * 获取医生首页统计数据
     * @param doctorId 医生ID
     * @param timeRange 时间范围
     */
    Map<String, Object> getDoctorDashboardStats(Long doctorId, String timeRange);
    
    /**
     * 获取随访员首页统计数据
     * @param workerId 随访员用户ID
     */
    Map<String, Object> getFollowupDashboardStats(Long workerId);
    
    /**
     * 获取家属首页统计数据
     * @param familyUserId 家属用户ID
     */
    Map<String, Object> getFamilyDashboardStats(Long familyUserId);
    
    /**
     * 获取系统统计概览
     * @param timeRange 时间范围
     */
    Map<String, Object> getSystemOverview(String timeRange);
    
    /**
     * 获取预警统计数据
     * @param startDate 开始日期
     * @param endDate 结束日期
     */
    Map<String, Object> getAlertStatistics(String startDate, String endDate);
    
    /**
     * 获取随访统计数据
     * @param startDate 开始日期
     * @param endDate 结束日期
     */
    Map<String, Object> getFollowupStatistics(String startDate, String endDate);
}
