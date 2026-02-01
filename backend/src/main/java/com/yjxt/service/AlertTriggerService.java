package com.yjxt.service;

import com.yjxt.entity.AlertEvent;
import com.yjxt.entity.HealthRecord;

import java.util.List;

/**
 * 预警自动触发服务接口
 * 用于在健康数据提交时自动检查预警规则并生成预警事件
 */
public interface AlertTriggerService {
    
    /**
     * 检查健康记录并触发预警
     * @param healthRecord 健康记录
     * @return 触发的预警事件列表
     */
    List<AlertEvent> checkAndTriggerAlert(HealthRecord healthRecord);
    
    /**
     * 根据老年人ID分配处理人
     * 中低风险：派给网格随访员
     * 高风险：派给随访员和医生
     * @param alertEvent 预警事件
     */
    void dispatchAlert(AlertEvent alertEvent);
}
