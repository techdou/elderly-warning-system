package com.yjxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.ElderlyChronicDisease;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.entity.FamilyBinding;

import java.util.List;

/**
 * 老年人服务接口
 */
public interface ElderlyService {
    
    // ========== 老年人档案相关 ==========
    
    /**
     * 获取老年人分页列表
     */
    Page<ElderlyInfo> getElderlyPage(Page<ElderlyInfo> page, String name, Long communityId, Long gridWorkerId, Integer status);
    
    /**
     * 获取老年人详情
     */
    ElderlyInfo getElderlyById(Long id);
    
    /**
     * 根据身份证号获取老年人
     */
    ElderlyInfo getElderlyByIdCard(String idCard);
    
    /**
     * 新增老年人档案
     */
    void addElderly(ElderlyInfo elderly);
    
    /**
     * 修改老年人档案
     */
    void updateElderly(ElderlyInfo elderly);
    
    /**
     * 删除老年人档案
     */
    void deleteElderly(Long id);
    
    /**
     * 获取网格员管辖的老年人列表
     */
    Page<ElderlyInfo> getElderlyByGridWorker(Page<ElderlyInfo> page, Long userId);
    
    /**
     * 根据社区获取老年人分页列表（网格员用）
     */
    Page<ElderlyInfo> getElderlyPageByCommunity(Page<ElderlyInfo> page, Long communityId, String name);
    
    /**
     * 根据多个社区获取老年人分页列表（医生用）
     */
    Page<ElderlyInfo> getElderlyPageByCommunities(Page<ElderlyInfo> page, String name, List<Long> communityIds, Integer status);
    
    /**
     * 根据用户ID获取网格员ID
     */
    Long getGridWorkerIdByUserId(Long userId);
    
    // ========== 家属绑定相关 ==========
    
    /**
     * 绑定家属
     */
    void bindFamily(Long elderlyId, Long familyUserId, String relationship, Integer isPrimary);
    
    /**
     * 解绑家属
     */
    void unbindFamily(Long elderlyId, Long familyUserId);
    
    /**
     * 获取家属绑定的老年人列表
     */
    List<ElderlyInfo> getElderlyByFamilyUser(Long familyUserId);
    
    /**
     * 获取老年人的家属列表
     */
    List<FamilyBinding> getFamilyBindings(Long elderlyId);
    
    // ========== 慢性病关联相关 ==========
    
    /**
     * 添加老年人慢性病
     */
    void addElderlyDisease(ElderlyChronicDisease disease);
    
    /**
     * 修改老年人慢性病
     */
    void updateElderlyDisease(ElderlyChronicDisease disease);
    
    /**
     * 删除老年人慢性病
     */
    void deleteElderlyDisease(Long id);
    
    /**
     * 获取老年人的慢性病列表
     */
    List<ElderlyChronicDisease> getElderlyDiseases(Long elderlyId);
}
