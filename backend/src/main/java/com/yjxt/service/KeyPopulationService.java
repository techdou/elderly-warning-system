package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.entity.ElderlyTag;
import com.yjxt.entity.MentalAssessment;
import com.yjxt.entity.MentalIncidentReport;
import com.yjxt.entity.TagFollowupPolicy;

import java.util.List;
import java.util.Map;

public interface KeyPopulationService {

    List<ElderlyTag> getElderlyTags(Long elderlyId);

    void replaceElderlyTags(Long elderlyId, List<ElderlyTag> tags);

    List<TagFollowupPolicy> listTagPolicies();

    void saveTagPolicy(TagFollowupPolicy policy);

    Page<MentalAssessment> getMentalAssessmentPage(Page<MentalAssessment> page, Long elderlyId);

    void addMentalAssessment(MentalAssessment assessment);

    Page<MentalIncidentReport> getMentalIncidentPage(Page<MentalIncidentReport> page, Long elderlyId, Integer status);

    void reportMentalIncident(MentalIncidentReport report);

    /** 更新事件处置状态（1-处理中 / 2-已处理），含处置备注 */
    void updateIncidentStatus(Long incidentId, Integer status, String handleRemark, Long handlerId);

    Map<String, Object> getCombinedRisk(Long elderlyId);

    void generateDenseFollowupTasks(Long elderlyId);

    /** 获取重点人群老年人分页列表 */
    Page<ElderlyInfo> getKeyPersonPage(Page<ElderlyInfo> page, String name, String tagCode);
}
