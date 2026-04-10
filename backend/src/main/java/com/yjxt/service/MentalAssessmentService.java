package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.MentalAssessment;
import com.yjxt.entity.MentalIncidentReport;

/**
 * 精神状态监测服务接口
 */
public interface MentalAssessmentService {

    /** 新增精神状态评估 */
    void addAssessment(MentalAssessment assessment);

    /** 分页查询评估记录 */
    Page<MentalAssessment> getAssessmentPage(Page<MentalAssessment> page, Long elderlyId);

    /** 获取评估详情 */
    MentalAssessment getAssessmentById(Long id);

    /** 新增精神异常事件上报 */
    void reportIncident(MentalIncidentReport report);

    /** 分页查询事件上报 */
    Page<MentalIncidentReport> getIncidentPage(Page<MentalIncidentReport> page, Long elderlyId, Integer status);

    /** 获取上报详情 */
    MentalIncidentReport getIncidentById(Long id);

    /** 更新上报处置状态 */
    void updateIncidentStatus(Long id, Integer status);
}
