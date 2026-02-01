package com.yjxt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.common.PageQuery;
import com.yjxt.common.PageResult;
import com.yjxt.common.Result;
import com.yjxt.entity.ElderlyChronicDisease;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.entity.FamilyBinding;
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
    
    // ========== 老年人档案相关 ==========
    
    /**
     * 获取老年人列表（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<ElderlyInfo>> list(
            PageQuery pageQuery,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) Long gridWorkerId,
            @RequestParam(required = false) Integer status) {
        Page<ElderlyInfo> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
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
        // 如果没有指定网格员，自动关联到当前登录的网格员
        if (elderlyInfo.getGridWorkerId() == null) {
            Long userId = SecurityUtils.getCurrentUserId();
            Long gridWorkerId = elderlyService.getGridWorkerIdByUserId(userId);
            if (gridWorkerId != null) {
                elderlyInfo.setGridWorkerId(gridWorkerId);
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
     */
    @GetMapping("/grid/list")
    public Result<PageResult<ElderlyInfo>> gridList(
            PageQuery pageQuery,
            @RequestParam(required = false) Long workerId) {
        // 如果没有传递workerId，使用当前登录用户ID
        if (workerId == null) {
            workerId = SecurityUtils.getCurrentUserId();
        }
        Page<ElderlyInfo> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        Page<ElderlyInfo> result = elderlyService.getElderlyByGridWorker(page, workerId);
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
