package com.yjxt.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.*;
import com.yjxt.mapper.CommunityDoctorMapper;
import com.yjxt.mapper.GridWorkerMapper;
import com.yjxt.security.SecurityUtils;
import com.yjxt.service.ElderlyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 老年人档案控制器
 */
@RestController
@RequestMapping("/elderly")
@RequiredArgsConstructor
public class ElderlyController {
    
    private final ElderlyService elderlyService;
    private final CommunityDoctorMapper communityDoctorMapper;
    private final GridWorkerMapper gridWorkerMapper;
    
    // ========== 老年人档案相关 ==========
    
    /**
     * 获取老年人列表（分页）
     * 根据角色进行数据权限过滤：
     * - 医生：只能看到自己负责社区的老人
     * - 管理员：可以看到所有老人
     */
    @GetMapping("/list")
    public Result<PageResult<ElderlyInfo>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) Long gridWorkerId,
            @RequestParam(required = false) Integer status) {
        Page<ElderlyInfo> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        
        String role = SecurityUtils.getCurrentRole();
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 医生角色：只能查看自己负责社区的老人
        if ("doctor".equals(role)) {
            // 查询医生负责的社区列表
            LambdaQueryWrapper<CommunityDoctor> cdWrapper = new LambdaQueryWrapper<>();
            cdWrapper.eq(CommunityDoctor::getDoctorUserId, userId)
                     .eq(CommunityDoctor::getStatus, 1)
                     .eq(CommunityDoctor::getDeleted, 0);
            java.util.List<CommunityDoctor> doctorCommunities = communityDoctorMapper.selectList(cdWrapper);
            
            if (doctorCommunities.isEmpty()) {
                // 医生没有负责任何社区，返回空列表
                return Result.success(PageResult.of(new Page<>()));
            }
            
            java.util.List<Long> communityIds = doctorCommunities.stream()
                    .map(CommunityDoctor::getCommunityId)
                    .collect(java.util.stream.Collectors.toList());
            
            Page<ElderlyInfo> result = elderlyService.getElderlyPageByCommunities(page, name, communityIds, status);
            return Result.success(PageResult.of(result));
        }
        
        // 管理员或其他角色：返回全部数据
        Page<ElderlyInfo> result = elderlyService.getElderlyPage(page, name, communityId, gridWorkerId, status);
        return Result.success(PageResult.of(result));
    }
    
    /**
     * 获取老年人详情
     */
    @GetMapping("/{id}")
    public Result<ElderlyInfo> getById(@PathVariable Long id) {
        ElderlyInfo elderly = elderlyService.getElderlyById(id);
        return Result.success(elderly);
    }
    
    /**
     * 新增老年人档案
     */
    @PostMapping
    public Result<Void> add(@RequestBody ElderlyInfo elderlyInfo) {
        Long userId = SecurityUtils.getCurrentUserId();
        String role = SecurityUtils.getCurrentRole();
        
        // 如果是随访人员，自动关联网格员和社区
        if ("followup".equals(role)) {
            GridWorker worker = gridWorkerMapper.selectByUserId(userId);
            if (worker != null) {
                // 自动设置网格员ID
                if (elderlyInfo.getGridWorkerId() == null) {
                    elderlyInfo.setGridWorkerId(worker.getId());
                }
                // 自动继承网格员的社区ID
                if (elderlyInfo.getCommunityId() == null && worker.getCommunityId() != null) {
                    elderlyInfo.setCommunityId(worker.getCommunityId());
                }
            }
        }
        
        elderlyService.addElderly(elderlyInfo);
        return Result.success();
    }
    
    /**
     * 修改老年人档案
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ElderlyInfo elderlyInfo) {
        elderlyInfo.setId(id);
        elderlyService.updateElderly(elderlyInfo);
        return Result.success();
    }
    
    /**
     * 删除老年人档案
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        elderlyService.deleteElderly(id);
        return Result.success();
    }
    
    /**
     * 获取网格员管辖的老年人列表
     * 根据网格员所属社区进行数据权限过滤
     */
    @GetMapping("/grid/list")
    public Result<PageResult<ElderlyInfo>> gridList(
            PageQuery pageQuery,
            @RequestParam(required = false) Long workerId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) Long diseaseId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<ElderlyInfo> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        
        // 查询当前用户对应的网格员记录
        GridWorker worker = gridWorkerMapper.selectByUserId(userId);
        
        if (worker == null || worker.getCommunityId() == null) {
            // 没有网格员记录或没有分配社区，返回空列表
            return Result.success(PageResult.of(new Page<>()));
        }
        
        // 根据网格员所属社区查询老人
        Page<ElderlyInfo> result = elderlyService.getElderlyPageByCommunity(page, worker.getCommunityId(), name);
        return Result.success(PageResult.of(result));
    }
    
    // ========== 家属绑定相关 ==========
    
    /**
     * 绑定家属
     */
    @PostMapping("/{elderlyId}/bindFamily")
    public Result<Void> bindFamily(
            @PathVariable Long elderlyId,
            @RequestBody Map<String, Object> params) {
        Long familyUserId = Long.valueOf(params.get("familyUserId").toString());
        String relationship = (String) params.get("relationship");
        Integer isPrimary = params.get("isPrimary") != null ? (Integer) params.get("isPrimary") : 0;
        elderlyService.bindFamily(elderlyId, familyUserId, relationship, isPrimary);
        return Result.success();
    }
    
    /**
     * 解绑家属
     */
    @DeleteMapping("/{elderlyId}/unbindFamily")
    public Result<Void> unbindFamily(
            @PathVariable Long elderlyId,
            @RequestParam Long familyUserId) {
        elderlyService.unbindFamily(elderlyId, familyUserId);
        return Result.success();
    }
    
    /**
     * 获取家属绑定的老年人列表
     */
    @GetMapping("/family/bindList")
    public Result<List<ElderlyInfo>> getFamilyBindList() {
        Long familyUserId = SecurityUtils.getCurrentUserId();
        List<ElderlyInfo> list = elderlyService.getElderlyByFamilyUser(familyUserId);
        return Result.success(list);
    }
    
    /**
     * 获取老年人的家属列表
     */
    @GetMapping("/{elderlyId}/families")
    public Result<List<FamilyBinding>> getFamilies(@PathVariable Long elderlyId) {
        List<FamilyBinding> list = elderlyService.getFamilyBindings(elderlyId);
        return Result.success(list);
    }
    
    /**
     * 根据身份证号查询老年人
     */
    @GetMapping("/findByIdCard")
    public Result<ElderlyInfo> findByIdCard(@RequestParam String idCard) {
        ElderlyInfo elderly = elderlyService.getElderlyByIdCard(idCard);
        if (elderly == null) {
            return Result.error("未找到该老年人信息");
        }
        return Result.success(elderly);
    }
    
    /**
     * 根据身份证号绑定老年人（家属端使用）
     */
    @PostMapping("/bindByIdCard")
    public Result<Void> bindByIdCard(@RequestBody Map<String, Object> params) {
        String name = (String) params.get("name");
        String idCard = (String) params.get("idCard");
        String relationship = (String) params.get("relationship");
        
        // 查找老年人
        ElderlyInfo elderly = elderlyService.getElderlyByIdCard(idCard);
        if (elderly == null) {
            return Result.error("未找到该老年人信息，请确认身份证号正确");
        }
        
        // 验证姓名是否匹配
        if (!elderly.getName().equals(name)) {
            return Result.error("姓名与身份证号不匹配");
        }
        
        // 绑定
        Long familyUserId = SecurityUtils.getCurrentUserId();
        elderlyService.bindFamily(elderly.getId(), familyUserId, relationship, 0);
        return Result.success();
    }
    
    // ========== 慢性病关联相关 ==========
    
    /**
     * 获取老年人的慢性病列表
     */
    @GetMapping("/{elderlyId}/diseases")
    public Result<List<ElderlyChronicDisease>> getDiseases(@PathVariable Long elderlyId) {
        List<ElderlyChronicDisease> list = elderlyService.getElderlyDiseases(elderlyId);
        return Result.success(list);
    }
    
    /**
     * 添加老年人慢性病
     */
    @PostMapping("/{elderlyId}/diseases")
    public Result<Void> addDisease(@PathVariable Long elderlyId, @RequestBody ElderlyChronicDisease disease) {
        disease.setElderlyId(elderlyId);
        elderlyService.addElderlyDisease(disease);
        return Result.success();
    }
    
    /**
     * 修改老年人慢性病
     */
    @PutMapping("/diseases/{id}")
    public Result<Void> updateDisease(@PathVariable Long id, @RequestBody ElderlyChronicDisease disease) {
        disease.setId(id);
        elderlyService.updateElderlyDisease(disease);
        return Result.success();
    }
    
    /**
     * 删除老年人慢性病
     */
    @DeleteMapping("/diseases/{id}")
    public Result<Void> deleteDisease(@PathVariable Long id) {
        elderlyService.deleteElderlyDisease(id);
        return Result.success();
    }
}
