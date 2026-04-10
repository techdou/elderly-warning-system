package com.yjxt.controller;

import com.yjxt.common.Result;
import com.yjxt.entity.FamilyBinding;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.GuardianService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 监护人代管控制器
 * 与现有家属绑定兼容，新增授权范围（代填/接收预警/查看医嘱）
 */
@RestController
@RequestMapping("/guardian")
@RequiredArgsConstructor
public class GuardianController {

    private final GuardianService guardianService;

    /**
     * 监护人绑定患者（患者可无账号，按身份证号绑定）
     * {
     *   "elderlyIdCard": "310...",
     *   "relationship": "子女",
     *   "canFillReport": true,
     *   "canReceiveAlert": true,
     *   "canViewOrder": true
     * }
     */
    @PostMapping("/bind")
    public Result<Void> bind(@RequestBody Map<String, Object> params) {
        Long guardianUserId = SecurityUtils.getCurrentUserId();
        String elderlyIdCard  = (String) params.get("elderlyIdCard");
        String relationship   = (String) params.get("relationship");
        Boolean canFill   = Boolean.parseBoolean(String.valueOf(params.getOrDefault("canFillReport",  "true")));
        Boolean canAlert  = Boolean.parseBoolean(String.valueOf(params.getOrDefault("canReceiveAlert","true")));
        Boolean canOrder  = Boolean.parseBoolean(String.valueOf(params.getOrDefault("canViewOrder",   "true")));
        guardianService.bindGuardian(guardianUserId, elderlyIdCard, relationship, canFill, canAlert, canOrder);
        return Result.success();
    }

    /** 更新授权范围 */
    @PutMapping("/binding/{id}/auth")
    public Result<Void> updateAuth(@PathVariable Long id,
                                    @RequestBody Map<String, Object> params) {
        Boolean canFill  = Boolean.parseBoolean(String.valueOf(params.getOrDefault("canFillReport",  "true")));
        Boolean canAlert = Boolean.parseBoolean(String.valueOf(params.getOrDefault("canReceiveAlert","true")));
        Boolean canOrder = Boolean.parseBoolean(String.valueOf(params.getOrDefault("canViewOrder",   "true")));
        guardianService.updateAuthScope(id, canFill, canAlert, canOrder);
        return Result.success();
    }

    /** 解绑 */
    @DeleteMapping("/binding/{id}")
    public Result<Void> unbind(@PathVariable Long id) {
        guardianService.unbind(id);
        return Result.success();
    }

    /** 当前监护人绑定的所有患者 */
    @GetMapping("/my/patients")
    public Result<List<FamilyBinding>> myPatients() {
        return Result.success(guardianService.getByGuardianUserId(SecurityUtils.getCurrentUserId()));
    }

    /** 查询某患者的所有监护人 */
    @GetMapping("/elderly/{elderlyId}/guardians")
    public Result<List<FamilyBinding>> getGuardians(@PathVariable Long elderlyId) {
        return Result.success(guardianService.getByElderlyId(elderlyId));
    }

    /** 校验当前监护人的权限 */
    @GetMapping("/check-permission")
    public Result<Map<String, Boolean>> checkPermission(@RequestParam Long elderlyId) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(Map.of(
                "canFillReport",    guardianService.canFill(userId, elderlyId),
                "canReceiveAlert",  guardianService.canAlert(userId, elderlyId),
                "canViewOrder",     guardianService.canViewOrder(userId, elderlyId)
        ));
    }
}
