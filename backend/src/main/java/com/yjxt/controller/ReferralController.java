package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.Referral;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.ReferralService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 转诊控制器
 */
@RestController
@RequestMapping("/referral")
@RequiredArgsConstructor
public class ReferralController {
    
    private final ReferralService referralService;
    
    /**
     * 获取转诊列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<Referral>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Integer status) {
        Page<Referral> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<Referral> result = referralService.getReferralPage(page, elderlyId, doctorId, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取转诊详情
     */
    @GetMapping("/{id}")
    public Result<Referral> getById(@PathVariable Long id) {
        Referral referral = referralService.getReferralById(id);
        return Result.success(referral);
    }
    
    /**
     * 创建转诊
     */
    @PostMapping
    public Result<Void> create(@RequestBody Referral referral) {
        Long doctorId = SecurityUtils.getCurrentUserId();
        referral.setDoctorId(doctorId);
        referralService.createReferral(referral);
        return Result.success();
    }
    
    /**
     * 更新转诊
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Referral referral) {
        referral.setId(id);
        referralService.updateReferral(referral);
        return Result.success();
    }
    
    /**
     * 更新转诊状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        referralService.updateStatus(id, params.get("status"));
        return Result.success();
    }
    
    /**
     * 完成转诊
     */
    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @RequestBody Map<String, String> params) {
        referralService.completeReferral(id, params.get("result"), params.get("feedback"));
        return Result.success();
    }
    
    /**
     * 取消转诊
     */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody Map<String, String> params) {
        referralService.cancelReferral(id, params.get("reason"));
        return Result.success();
    }
    
    /**
     * 获取老年人的转诊历史
     */
    @GetMapping("/elderly/{elderlyId}")
    public Result<List<Referral>> getByElderlyId(@PathVariable Long elderlyId) {
        List<Referral> list = referralService.getByElderlyId(elderlyId);
        return Result.success(list);
    }
    
    /**
     * 获取医生的转诊记录
     */
    @GetMapping("/doctor/my")
    public Result<List<Referral>> getMyReferrals() {
        Long doctorId = SecurityUtils.getCurrentUserId();
        List<Referral> list = referralService.getByDoctorId(doctorId);
        return Result.success(list);
    }
}
