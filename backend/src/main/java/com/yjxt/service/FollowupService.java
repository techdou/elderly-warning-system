package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.FollowupRecord;
import com.yjxt.entity.FollowupTask;
import com.yjxt.entity.WorkLog;
import com.yjxt.entity.HomeService;

import java.util.Map;

/**
 * 随访服务接口
 */
public interface FollowupService {
    
    // ========== 随访任务相关 ==========
    
    /**
     * 获取随访任务分页列表
     */
    Page<FollowupTask> getTaskPage(Page<FollowupTask> page, Long workerId, Long elderlyId, Integer status, Integer taskType);
    
    /**
     * 获取随访任务详情
     */
    FollowupTask getTaskById(Long id);
    
    /**
     * 新增随访任务
     */
    void addTask(FollowupTask task);
    
    /**
     * 修改随访任务
     */
    void updateTask(FollowupTask task);
    
    /**
     * 开始执行任务
     */
    void startTask(Long taskId);
    
    /**
     * 完成随访任务
     */
    void completeTask(Long taskId, FollowupRecord record);
    
    /**
     * 取消随访任务
     */
    void cancelTask(Long taskId, String reason);
    
    // ========== 随访记录相关 ==========
    
    /**
     * 获取随访记录分页列表
     */
    Page<FollowupRecord> getRecordPage(Page<FollowupRecord> page, Long workerId, Long elderlyId, Integer followupMethod);
    
    /**
     * 获取随访记录详情
     */
    FollowupRecord getRecordById(Long id);
    
    /**
     * 新增随访记录
     */
    void addRecord(FollowupRecord record);
    
    // ========== 工作统计相关 ==========
    
    /**
     * 获取工作统计数据
     */
    Map<String, Object> getWorkStatistics(Long workerId, String startDate, String endDate);
    
    // ========== 工作日志相关 ==========
    
    /**
     * 获取工作日志分页列表
     */
    Page<WorkLog> getWorkLogPage(Page<WorkLog> page, Long workerId, String startDate, String endDate, Integer logType);
    
    /**
     * 获取工作日志详情
     */
    WorkLog getWorkLogById(Long id);
    
    /**
     * 新增工作日志
     */
    void addWorkLog(WorkLog workLog);
    
    /**
     * 修改工作日志
     */
    void updateWorkLog(WorkLog workLog);
    
    /**
     * 删除工作日志
     */
    void deleteWorkLog(Long id);
    
    // ========== 上门服务相关 ==========
    
    /**
     * 获取上门服务分页列表
     */
    Page<HomeService> getHomeServicePage(Page<HomeService> page, Long workerId, Long elderlyId, 
                                          String elderlyName, Integer serviceType, Integer status);
    
    /**
     * 获取上门服务详情
     */
    HomeService getHomeServiceById(Long id);
    
    /**
     * 新增上门服务
     */
    void addHomeService(HomeService homeService);
    
    /**
     * 开始上门服务
     */
    void startHomeService(Long id);
    
    /**
     * 完成上门服务
     */
    void completeHomeService(Long id, HomeService result);
    
    /**
     * 取消上门服务
     */
    void cancelHomeService(Long id, String reason);
}
