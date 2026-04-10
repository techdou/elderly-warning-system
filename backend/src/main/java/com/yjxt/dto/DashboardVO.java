package com.yjxt.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 统计看板数据VO
 */
@Data
public class DashboardVO {
    
    /**
     * 辖区总人数
     */
    private Long totalElderly;
    
    /**
     * 精神障碍患者数
     */
    private Long mentalDisorderCount;
    
    /**
     * 慢性病患者数
     */
    private Long chronicDiseaseCount;
    
    /**
     * 待处理上报数
     */
    private Long pendingReportCount;
    
    /**
     * 待随访数
     */
    private Long pendingFollowupCount;
    
    /**
     * 预警数
     */
    private Long alertCount;
    
    /**
     * 网格员工作负荷（仅管理员可见）
     */
    private List<WorkerLoadVO> workerLoads;
    
    /**
     * 我的上报记录数（仅网格员可见）
     */
    private Long myReportCount;
    
    @Data
    public static class WorkerLoadVO {
        private Long workerId;
        private String workerName;
        private Integer elderlyCount;
        private Integer pendingTasks;
    }
}
