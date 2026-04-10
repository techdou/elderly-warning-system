package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.AlertEvent;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.entity.ElderlyTag;
import com.yjxt.entity.FollowupTask;
import com.yjxt.entity.MentalAssessment;
import com.yjxt.entity.MentalIncidentReport;
import com.yjxt.entity.TagFollowupPolicy;
import com.yjxt.mapper.AlertEventMapper;
import com.yjxt.mapper.ElderlyInfoMapper;
import com.yjxt.mapper.ElderlyTagMapper;
import com.yjxt.mapper.FollowupTaskMapper;
import com.yjxt.mapper.MentalAssessmentMapper;
import com.yjxt.mapper.MentalIncidentReportMapper;
import com.yjxt.mapper.TagFollowupPolicyMapper;
import com.yjxt.service.KeyPopulationService;
import com.yjxt.service.ElderlyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KeyPopulationServiceImpl implements KeyPopulationService {

    private final ElderlyTagMapper elderlyTagMapper;
    private final TagFollowupPolicyMapper tagFollowupPolicyMapper;
    private final MentalAssessmentMapper mentalAssessmentMapper;
    private final MentalIncidentReportMapper mentalIncidentReportMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final AlertEventMapper alertEventMapper;
    private final FollowupTaskMapper followupTaskMapper;
    private final ElderlyService elderlyService;

    @Override
    public List<ElderlyTag> getElderlyTags(Long elderlyId) {
        return elderlyTagMapper.selectActiveByElderlyId(elderlyId);
    }

    @Override
    @Transactional
    public void replaceElderlyTags(Long elderlyId, List<ElderlyTag> tags) {
        LambdaQueryWrapper<ElderlyTag> clearWrapper = new LambdaQueryWrapper<>();
        clearWrapper.eq(ElderlyTag::getElderlyId, elderlyId);
        elderlyTagMapper.delete(clearWrapper);

        if (tags != null) {
            for (ElderlyTag tag : tags) {
                if (tag.getTagCode() == null || tag.getTagCode().isBlank()) {
                    continue;
                }
                tag.setElderlyId(elderlyId);
                if (tag.getStatus() == null) {
                    tag.setStatus(1);
                }
                elderlyTagMapper.insert(tag);
            }
        }

        ElderlyInfo elderly = elderlyInfoMapper.selectById(elderlyId);
        if (elderly != null) {
            elderly.setKeyPerson(tags != null && !tags.isEmpty() ? 1 : 0);
            elderlyInfoMapper.updateById(elderly);
        }

        generateDenseFollowupTasks(elderlyId);
    }

    @Override
    public List<TagFollowupPolicy> listTagPolicies() {
        LambdaQueryWrapper<TagFollowupPolicy> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(TagFollowupPolicy::getTagCode);
        return tagFollowupPolicyMapper.selectList(wrapper);
    }

    @Override
    public void saveTagPolicy(TagFollowupPolicy policy) {
        if (policy.getStatus() == null) {
            policy.setStatus(1);
        }
        if (policy.getId() == null) {
            tagFollowupPolicyMapper.insert(policy);
        } else {
            tagFollowupPolicyMapper.updateById(policy);
        }
    }

    @Override
    public Page<MentalAssessment> getMentalAssessmentPage(Page<MentalAssessment> page, Long elderlyId) {
        LambdaQueryWrapper<MentalAssessment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(elderlyId != null, MentalAssessment::getElderlyId, elderlyId)
                .orderByDesc(MentalAssessment::getAssessmentTime);
        return mentalAssessmentMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public void addMentalAssessment(MentalAssessment assessment) {
        if (assessment.getAssessmentTime() == null) {
            assessment.setAssessmentTime(LocalDateTime.now());
        }
        if (assessment.getMentalRiskLevel() == null || assessment.getMentalRiskLevel().isBlank()) {
            assessment.setMentalRiskLevel(calcMentalRiskLevel(assessment));
        }
        mentalAssessmentMapper.insert(assessment);

        // 精神评估数据同步：自动标记重点人群并补充默认标签
        markAsKeyPopulation(assessment.getElderlyId(), "mental_disorder", "精神障碍");
        // 同步严重程度/病种标签（根据 ElderlyInfo 上的 severityLevel/mentalDisease 自动创建对应标签）
        elderlyService.syncMentalTags(assessment.getElderlyId());

        if ("high".equals(assessment.getMentalRiskLevel()) || "urgent".equals(assessment.getMentalRiskLevel())) {
            createMentalAlert(assessment.getElderlyId(), "mental_assessment", assessment.getMentalRiskLevel(), "精神状态评估异常，需优先处置");
            createHighPriorityFollowupTask(assessment.getElderlyId(), "mental_risk", "精神评估触发高优先级随访任务");
        }
    }

    @Override
    public Page<MentalIncidentReport> getMentalIncidentPage(Page<MentalIncidentReport> page, Long elderlyId, Integer status) {
        LambdaQueryWrapper<MentalIncidentReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(elderlyId != null, MentalIncidentReport::getElderlyId, elderlyId)
                .eq(status != null, MentalIncidentReport::getStatus, status)
                .orderByDesc(MentalIncidentReport::getIncidentTime);
        return mentalIncidentReportMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public void reportMentalIncident(MentalIncidentReport report) {
        if (report.getIncidentTime() == null) {
            report.setIncidentTime(LocalDateTime.now());
        }
        if (report.getSeverityLevel() == null || report.getSeverityLevel().isBlank()) {
            report.setSeverityLevel(report.getUrgent() != null && report.getUrgent() == 1 ? "urgent" : "high");
        }
        if (report.getStatus() == null) {
            report.setStatus(0);
        }
        mentalIncidentReportMapper.insert(report);

        // 异常上报数据同步：自动标记重点人群并补充默认标签
        markAsKeyPopulation(report.getElderlyId(), "mental_disorder", "精神障碍");
        // 同步严重程度/病种标签
        elderlyService.syncMentalTags(report.getElderlyId());

        createMentalAlert(report.getElderlyId(), report.getIncidentType(), report.getSeverityLevel(), report.getDescription());
        createHighPriorityFollowupTask(report.getElderlyId(), "mental_risk", "精神异常快速上报触发高优先级任务");
    }

    @Override
    public Map<String, Object> getCombinedRisk(Long elderlyId) {
        Map<String, Object> result = new HashMap<>();

        // 慢病风险（最近一次非精神类预警）
        LambdaQueryWrapper<AlertEvent> chronicWrapper = new LambdaQueryWrapper<>();
        chronicWrapper.eq(AlertEvent::getElderlyId, elderlyId)
                .ne(AlertEvent::getAlertType, "mental_assessment")
                .orderByDesc(AlertEvent::getAlertTime)
                .last("LIMIT 1");
        AlertEvent latestChronicAlert = alertEventMapper.selectOne(chronicWrapper);

        // 精神评估风险
        LambdaQueryWrapper<MentalAssessment> mentalWrapper = new LambdaQueryWrapper<>();
        mentalWrapper.eq(MentalAssessment::getElderlyId, elderlyId)
                .orderByDesc(MentalAssessment::getAssessmentTime)
                .last("LIMIT 1");
        MentalAssessment latestMental = mentalAssessmentMapper.selectOne(mentalWrapper);

        String chronicRisk = latestChronicAlert == null ? "low" : latestChronicAlert.getRiskLevel();
        String mentalRisk = latestMental == null ? "low" : latestMental.getMentalRiskLevel();

        // 基础综合风险（慢病 + 精神评估）
        String baseCombined = pickHigherRisk(chronicRisk, mentalRisk);

        // 纳入 severityLevel（严重程度）和 riskLevel（0-5危险性等级）修正
        ElderlyInfo elderly = elderlyInfoMapper.selectById(elderlyId);
        String severityRisk = "low";
        String dangerRisk = "low";
        if (elderly != null) {
            // 严重程度 → 风险等级映射
            if (elderly.getSeverityLevel() != null) {
                severityRisk = switch (elderly.getSeverityLevel()) {
                    case 3 -> "urgent";   // 重度 → 紧急
                    case 2 -> "high";     // 中度 → 高风险
                    case 1 -> "medium";   // 轻度 → 中风险
                    default -> "low";
                };
            }
            // 0-5 级危险性等级 → 风险等级映射（按国家规范）
            if (elderly.getRiskLevel() != null) {
                dangerRisk = switch (elderly.getRiskLevel()) {
                    case 5, 4 -> "urgent";   // 4-5级 → 紧急
                    case 3 -> "high";        // 3级 → 高风险
                    case 2 -> "medium";      // 2级 → 中风险
                    case 1, 0 -> "low";      // 0-1级 → 低风险
                    default -> "low";
                };
            }
        }

        // 取所有维度中最高风险
        String combinedRisk = pickHigherRisk(pickHigherRisk(baseCombined, severityRisk), dangerRisk);

        result.put("elderlyId", elderlyId);
        result.put("chronicRisk", chronicRisk);
        result.put("mentalRisk", mentalRisk);
        result.put("severityRisk", severityRisk);
        result.put("dangerRisk", dangerRisk);
        result.put("combinedRisk", combinedRisk);
        result.put("severityLevel", elderly != null ? elderly.getSeverityLevel() : null);
        result.put("riskLevel", elderly != null ? elderly.getRiskLevel() : null);
        result.put("needHighPriority", "high".equals(combinedRisk) || "urgent".equals(combinedRisk));
        return result;
    }

    @Override
    @Transactional
    public void generateDenseFollowupTasks(Long elderlyId) {
        ElderlyInfo elderly = elderlyInfoMapper.selectById(elderlyId);
        if (elderly == null || elderly.getGridWorkerId() == null) {
            return;
        }

        List<ElderlyTag> tags = getElderlyTags(elderlyId);
        if (tags.isEmpty()) {
            return;
        }

        int minIntervalDays = 30;
        for (ElderlyTag tag : tags) {
            TagFollowupPolicy policy = tagFollowupPolicyMapper.selectActiveByTagCode(tag.getTagCode());
            if (policy != null && policy.getFollowupIntervalDays() != null) {
                minIntervalDays = Math.min(minIntervalDays, policy.getFollowupIntervalDays());
            }
        }

        LambdaQueryWrapper<FollowupTask> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(FollowupTask::getElderlyId, elderlyId)
                .eq(FollowupTask::getTaskScene, "key_population")
                .in(FollowupTask::getStatus, 0, 1)
                .orderByAsc(FollowupTask::getPlanTime)
                .last("LIMIT 1");
        FollowupTask pendingTask = followupTaskMapper.selectOne(pendingWrapper);
        if (pendingTask != null) {
            return;
        }

        FollowupTask task = new FollowupTask();
        task.setElderlyId(elderlyId);
        task.setWorkerId(elderly.getGridWorkerId());
        task.setTaskType(1);
        task.setTaskSource(1);
        task.setTaskScene("key_population");
        task.setPriority(2);
        task.setPlanTime(LocalDateTime.now().plusDays(minIntervalDays));
        task.setDescription("重点人群自动生成密集随访任务");
        task.setStatus(0);
        followupTaskMapper.insert(task);
    }

    private void createMentalAlert(Long elderlyId, String alertType, String riskLevel, String description) {
        AlertEvent event = new AlertEvent();
        event.setElderlyId(elderlyId);
        event.setAlertType(alertType == null ? "mental_event" : alertType);
        event.setRiskLevel(riskLevel == null ? "high" : riskLevel);
        event.setTitle("精神异常高优先级预警");
        event.setDescription(description);
        event.setAlertTime(LocalDateTime.now());
        event.setStatus(0);
        alertEventMapper.insert(event);
    }

    private void createHighPriorityFollowupTask(Long elderlyId, String scene, String description) {
        ElderlyInfo elderly = elderlyInfoMapper.selectById(elderlyId);
        if (elderly == null || elderly.getGridWorkerId() == null) {
            return;
        }

        FollowupTask task = new FollowupTask();
        task.setElderlyId(elderlyId);
        task.setWorkerId(elderly.getGridWorkerId());
        task.setTaskType(2);
        task.setTaskSource(3);
        task.setTaskScene(scene);
        task.setPriority(3);
        task.setPlanTime(LocalDateTime.now().plusHours(2));
        task.setDescription(description);
        task.setStatus(0);
        followupTaskMapper.insert(task);
    }

    private String calcMentalRiskLevel(MentalAssessment assessment) {
        int totalScore = safeScore(assessment.getEmotionStability())
                + safeScore(assessment.getSleepQuality())
                + safeScore(assessment.getImpulseBehavior())
                + safeScore(assessment.getCognitiveStatus());

        if (totalScore >= 17) {
            return "urgent";
        }
        if (totalScore >= 13) {
            return "high";
        }
        if (totalScore >= 8) {
            return "medium";
        }
        return "low";
    }

    private int safeScore(Integer score) {
        if (score == null) {
            return 1;
        }
        return Math.max(1, Math.min(score, 5));
    }

    private String pickHigherRisk(String left, String right) {
        return riskRank(left) >= riskRank(right) ? normalizeRisk(left) : normalizeRisk(right);
    }

    private int riskRank(String riskLevel) {
        return switch (normalizeRisk(riskLevel)) {
            case "urgent" -> 4;
            case "high" -> 3;
            case "medium" -> 2;
            default -> 1;
        };
    }

    private String normalizeRisk(String riskLevel) {
        if (riskLevel == null) {
            return "low";
        }
        String normalized = riskLevel.trim().toLowerCase();
        if (Objects.equals(normalized, "紧急")) {
            return "urgent";
        }
        if (Objects.equals(normalized, "高")) {
            return "high";
        }
        if (Objects.equals(normalized, "中")) {
            return "medium";
        }
        if (Objects.equals(normalized, "低")) {
            return "low";
        }
        return switch (normalized) {
            case "urgent", "high", "medium", "low" -> normalized;
            default -> "low";
        };
    }

    @Override
    @Transactional
    public void updateIncidentStatus(Long incidentId, Integer status, String handleRemark, Long handlerId) {
        MentalIncidentReport report = mentalIncidentReportMapper.selectById(incidentId);
        if (report == null) {
            throw new RuntimeException("事件记录不存在");
        }
        report.setStatus(status);
        if (handleRemark != null) {
            report.setHandleRemark(handleRemark);
        }
        if (handlerId != null) {
            report.setHandlerId(handlerId);
        }
        if (status != null && status == 2) {
            report.setHandleTime(LocalDateTime.now());
        }
        mentalIncidentReportMapper.updateById(report);
    }

    @Override
    public Page<ElderlyInfo> getKeyPersonPage(Page<ElderlyInfo> page, String name, String tagCode) {
        // 标签维度：可筛选指定标签，也可取所有启用标签
        LambdaQueryWrapper<ElderlyTag> tagWrapper = new LambdaQueryWrapper<>();
        tagWrapper.eq(ElderlyTag::getStatus, 1);
        if (tagCode != null && !tagCode.isBlank()) {
            tagWrapper.eq(ElderlyTag::getTagCode, tagCode);
        }
        List<ElderlyTag> matchedTags = elderlyTagMapper.selectList(tagWrapper);
        Set<Long> taggedElderlyIds = matchedTags.stream()
                .map(ElderlyTag::getElderlyId)
                .collect(Collectors.toSet());

        // 若筛选具体标签且无命中，直接返回空页
        if (tagCode != null && !tagCode.isBlank() && taggedElderlyIds.isEmpty()) {
            page.setRecords(new ArrayList<>());
            page.setTotal(0);
            return page;
        }

        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> {
            w.eq(ElderlyInfo::getKeyPerson, 1);
            if (!taggedElderlyIds.isEmpty()) {
                w.or().in(ElderlyInfo::getId, taggedElderlyIds);
            }
        });
        if (name != null && !name.isBlank()) {
            wrapper.like(ElderlyInfo::getName, name);
        }
        wrapper.orderByDesc(ElderlyInfo::getCreateTime);
        return elderlyInfoMapper.selectPage(page, wrapper);
    }

    private void markAsKeyPopulation(Long elderlyId, String defaultTagCode, String defaultTagName) {
        if (elderlyId == null) {
            return;
        }

        ElderlyInfo elderly = elderlyInfoMapper.selectById(elderlyId);
        if (elderly != null && !Integer.valueOf(1).equals(elderly.getKeyPerson())) {
            elderly.setKeyPerson(1);
            elderlyInfoMapper.updateById(elderly);
        }

        LambdaQueryWrapper<ElderlyTag> existsWrapper = new LambdaQueryWrapper<>();
        existsWrapper.eq(ElderlyTag::getElderlyId, elderlyId)
                .eq(ElderlyTag::getTagCode, defaultTagCode)
                .eq(ElderlyTag::getStatus, 1);
        ElderlyTag exists = elderlyTagMapper.selectOne(existsWrapper);
        if (exists == null) {
            ElderlyTag tag = new ElderlyTag();
            tag.setElderlyId(elderlyId);
            tag.setTagCode(defaultTagCode);
            tag.setTagName(defaultTagName);
            tag.setStatus(1);
            elderlyTagMapper.insert(tag);
        }
    }
}
