package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.entity.ElderlyTag;
import com.yjxt.entity.MentalAssessment;
import com.yjxt.entity.MentalIncidentReport;
import com.yjxt.entity.TagFollowupPolicy;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.KeyPopulationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/key-population")
@RequiredArgsConstructor
public class KeyPopulationController {

    private final KeyPopulationService keyPopulationService;

    @GetMapping("/elderly/{elderlyId}/tags")
    public Result<List<ElderlyTag>> getTags(@PathVariable Long elderlyId) {
        return Result.success(keyPopulationService.getElderlyTags(elderlyId));
    }

    @PutMapping("/elderly/{elderlyId}/tags")
    public Result<Void> replaceTags(@PathVariable Long elderlyId, @RequestBody List<ElderlyTag> tags) {
        keyPopulationService.replaceElderlyTags(elderlyId, tags);
        return Result.success();
    }

    /** 获取重点人群老年人分页列表 */
    @GetMapping("/elderly/list")
    public Result<PageResult<ElderlyInfo>> listKeyPersonElderly(PageQuery pageQuery,
                                                                @RequestParam(required = false) String name,
                                                                @RequestParam(required = false) String tagCode) {
        Page<ElderlyInfo> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<ElderlyInfo> result = keyPopulationService.getKeyPersonPage(page, name, tagCode);
        return Result.success(PageResult.of(result));
    }

    @GetMapping("/tag-policy/list")
    public Result<List<TagFollowupPolicy>> listPolicies() {
        return Result.success(keyPopulationService.listTagPolicies());
    }

    @PostMapping("/tag-policy")
    public Result<Void> savePolicy(@RequestBody TagFollowupPolicy policy) {
        keyPopulationService.saveTagPolicy(policy);
        return Result.success();
    }

    @DeleteMapping("/tag-policy/{id}")
    public Result<Void> deletePolicy(@PathVariable Long id) {
        TagFollowupPolicy policy = new TagFollowupPolicy();
        policy.setId(id);
        policy.setStatus(0);
        keyPopulationService.saveTagPolicy(policy);
        return Result.success();
    }

    @GetMapping("/mental/assessment/list")
    public Result<PageResult<MentalAssessment>> listAssessments(PageQuery pageQuery,
                                                                @RequestParam(required = false) Long elderlyId) {
        Page<MentalAssessment> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<MentalAssessment> result = keyPopulationService.getMentalAssessmentPage(page, elderlyId);
        return Result.success(PageResult.of(result));
    }

    @PostMapping("/mental/assessment")
    public Result<Void> addAssessment(@RequestBody MentalAssessment assessment) {
        if (assessment.getAssessorId() == null) {
            assessment.setAssessorId(SecurityUtils.getCurrentUserId());
        }
        keyPopulationService.addMentalAssessment(assessment);
        return Result.success();
    }

    @GetMapping("/mental/incident/list")
    public Result<PageResult<MentalIncidentReport>> listIncidents(PageQuery pageQuery,
                                                                  @RequestParam(required = false) Long elderlyId,
                                                                  @RequestParam(required = false) Integer status) {
        Page<MentalIncidentReport> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<MentalIncidentReport> result = keyPopulationService.getMentalIncidentPage(page, elderlyId, status);
        return Result.success(PageResult.of(result));
    }

    @PostMapping("/mental/incident")
    public Result<Void> reportIncident(@RequestBody MentalIncidentReport report) {
        if (report.getReporterId() == null) {
            report.setReporterId(SecurityUtils.getCurrentUserId());
        }
        keyPopulationService.reportMentalIncident(report);
        return Result.success();
    }

    /** 更新事件处置状态 */
    @PutMapping("/mental/incident/{id}/status")
    public Result<Void> updateIncidentStatus(@PathVariable Long id,
                                             @RequestParam Integer status,
                                             @RequestParam(required = false) String handleRemark) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        keyPopulationService.updateIncidentStatus(id, status, handleRemark, currentUserId);
        return Result.success();
    }

    @GetMapping("/elderly/{elderlyId}/combined-risk")
    public Result<Map<String, Object>> combinedRisk(@PathVariable Long elderlyId) {
        return Result.success(keyPopulationService.getCombinedRisk(elderlyId));
    }

    @PostMapping("/elderly/{elderlyId}/generate-task")
    public Result<Void> generateDenseTask(@PathVariable Long elderlyId) {
        keyPopulationService.generateDenseFollowupTasks(elderlyId);
        return Result.success();
    }
}
