package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.ElderlyChronicDisease;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.entity.FamilyBinding;
import com.yjxt.entity.GridCommunity;
import com.yjxt.entity.GridWorker;
import com.yjxt.mapper.ElderlyChronicDiseaseMapper;
import com.yjxt.mapper.ElderlyInfoMapper;
import com.yjxt.mapper.FamilyBindingMapper;
import com.yjxt.mapper.GridCommunityMapper;
import com.yjxt.mapper.GridWorkerMapper;
import com.yjxt.service.ElderlyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 老年人服务实现
 */
@Service
@RequiredArgsConstructor
public class ElderlyServiceImpl implements ElderlyService {
    
    private final ElderlyInfoMapper elderlyInfoMapper;
    private final FamilyBindingMapper familyBindingMapper;
    private final ElderlyChronicDiseaseMapper elderlyChronicDiseaseMapper;
    private final GridWorkerMapper gridWorkerMapper;
    private final GridCommunityMapper gridCommunityMapper;
    
    // ========== 老年人档案相关 ==========
    
    @Override
    public Page<ElderlyInfo> getElderlyPage(Page<ElderlyInfo> page, String name, Long communityId, Long gridWorkerId, Integer status) {
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, ElderlyInfo::getName, name)
               .eq(communityId != null, ElderlyInfo::getCommunityId, communityId)
               .eq(gridWorkerId != null, ElderlyInfo::getGridWorkerId, gridWorkerId)
               .eq(status != null, ElderlyInfo::getStatus, status)
               .orderByDesc(ElderlyInfo::getCreateTime);
        Page<ElderlyInfo> result = elderlyInfoMapper.selectPage(page, wrapper);
        // 填充社区名称
        fillCommunityNames(result.getRecords());
        return result;
    }
    
    @Override
    public ElderlyInfo getElderlyById(Long id) {
        return elderlyInfoMapper.selectById(id);
    }
    
    @Override
    public ElderlyInfo getElderlyByIdCard(String idCard) {
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ElderlyInfo::getIdCard, idCard);
        return elderlyInfoMapper.selectOne(wrapper);
    }
    
    @Override
    public void addElderly(ElderlyInfo elderly) {
        // 检查身份证号是否已存在
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ElderlyInfo::getIdCard, elderly.getIdCard());
        if (elderlyInfoMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("该身份证号已存在");
        }
        if (elderly.getStatus() == null) {
            elderly.setStatus(1); // 在管
        }
        elderlyInfoMapper.insert(elderly);
    }
    
    @Override
    public void updateElderly(ElderlyInfo elderly) {
        elderlyInfoMapper.updateById(elderly);
    }
    
    @Override
    public void deleteElderly(Long id) {
        elderlyInfoMapper.deleteById(id);
    }
    
    @Override
    public Page<ElderlyInfo> getElderlyByGridWorker(Page<ElderlyInfo> page, Long userId) {
        // 通过用户ID找到网格员ID
        LambdaQueryWrapper<GridWorker> gwWrapper = new LambdaQueryWrapper<>();
        gwWrapper.eq(GridWorker::getUserId, userId)
                 .eq(GridWorker::getDeleted, 0);
        GridWorker worker = gridWorkerMapper.selectOne(gwWrapper);
        
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        
        if (worker != null) {
            // 如果有网格员记录，查询该网格员负责的老年人 或 该用户创建的老年人
            wrapper.and(w -> w.eq(ElderlyInfo::getGridWorkerId, worker.getId())
                              .or()
                              .eq(ElderlyInfo::getCreateBy, userId));
        } else {
            // 如果没有网格员记录，查询该用户创建的老年人
            wrapper.eq(ElderlyInfo::getCreateBy, userId);
        }
        
        wrapper.eq(ElderlyInfo::getStatus, 1)
               .orderByDesc(ElderlyInfo::getCreateTime);
        return elderlyInfoMapper.selectPage(page, wrapper);
    }
    
    @Override
    public Page<ElderlyInfo> getElderlyPageByCommunity(Page<ElderlyInfo> page, Long communityId, String name) {
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ElderlyInfo::getCommunityId, communityId)
               .like(name != null && !name.isEmpty(), ElderlyInfo::getName, name)
               .eq(ElderlyInfo::getStatus, 1)
               .orderByDesc(ElderlyInfo::getCreateTime);
        return elderlyInfoMapper.selectPage(page, wrapper);
    }
    
    @Override
    public Page<ElderlyInfo> getElderlyPageByCommunities(Page<ElderlyInfo> page, String name, List<Long> communityIds, Integer status) {
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ElderlyInfo::getCommunityId, communityIds)
               .like(name != null && !name.isEmpty(), ElderlyInfo::getName, name)
               .eq(status != null, ElderlyInfo::getStatus, status)
               .orderByDesc(ElderlyInfo::getCreateTime);
        Page<ElderlyInfo> result = elderlyInfoMapper.selectPage(page, wrapper);
        // 填充社区名称
        fillCommunityNames(result.getRecords());
        return result;
    }
    
    /**
     * 填充社区名称
     */
    private void fillCommunityNames(List<ElderlyInfo> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (ElderlyInfo elderly : list) {
            if (elderly.getCommunityId() != null) {
                GridCommunity community = gridCommunityMapper.selectById(elderly.getCommunityId());
                if (community != null) {
                    elderly.setCommunityName(community.getName());
                }
            }
        }
    }
    
    /**
     * 根据用户ID获取网格员ID
     */
    @Override
    public Long getGridWorkerIdByUserId(Long userId) {
        LambdaQueryWrapper<GridWorker> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GridWorker::getUserId, userId)
               .eq(GridWorker::getDeleted, 0);
        GridWorker worker = gridWorkerMapper.selectOne(wrapper);
        return worker != null ? worker.getId() : null;
    }
    
    // ========== 家属绑定相关 ==========
    
    @Override
    @Transactional
    public void bindFamily(Long elderlyId, Long familyUserId, String relationship, Integer isPrimary) {
        // 检查是否已绑定
        FamilyBinding existing = familyBindingMapper.selectByFamilyAndElderly(familyUserId, elderlyId);
        if (existing != null) {
            if (existing.getStatus() == 1) {
                throw new RuntimeException("已绑定该老年人");
            }
            // 重新激活
            existing.setStatus(1);
            existing.setRelationship(relationship);
            existing.setIsPrimary(isPrimary != null ? isPrimary : 0);
            existing.setBindtime(LocalDateTime.now());
            familyBindingMapper.updateById(existing);
            return;
        }
        
        // 新增绑定
        FamilyBinding binding = new FamilyBinding();
        binding.setFamilyUserId(familyUserId);
        binding.setElderlyId(elderlyId);
        binding.setRelationship(relationship);
        binding.setIsPrimary(isPrimary != null ? isPrimary : 0);
        binding.setBindtime(LocalDateTime.now());
        binding.setStatus(1);
        familyBindingMapper.insert(binding);
    }
    
    @Override
    public void unbindFamily(Long elderlyId, Long familyUserId) {
        FamilyBinding binding = familyBindingMapper.selectByFamilyAndElderly(familyUserId, elderlyId);
        if (binding == null) {
            throw new RuntimeException("未找到绑定关系");
        }
        binding.setStatus(0); // 解绑
        familyBindingMapper.updateById(binding);
    }
    
    @Override
    public List<ElderlyInfo> getElderlyByFamilyUser(Long familyUserId) {
        List<FamilyBinding> bindings = familyBindingMapper.selectByFamilyUserId(familyUserId);
        if (bindings.isEmpty()) {
            return List.of();
        }
        List<Long> elderlyIds = bindings.stream()
                .map(FamilyBinding::getElderlyId)
                .collect(Collectors.toList());
        return elderlyInfoMapper.selectBatchIds(elderlyIds);
    }
    
    @Override
    public List<FamilyBinding> getFamilyBindings(Long elderlyId) {
        return familyBindingMapper.selectByElderlyId(elderlyId);
    }
    
    // ========== 慢性病关联相关 ==========
    
    @Override
    public void addElderlyDisease(ElderlyChronicDisease disease) {
        elderlyChronicDiseaseMapper.insert(disease);
    }
    
    @Override
    public void updateElderlyDisease(ElderlyChronicDisease disease) {
        elderlyChronicDiseaseMapper.updateById(disease);
    }
    
    @Override
    public void deleteElderlyDisease(Long id) {
        elderlyChronicDiseaseMapper.deleteById(id);
    }
    
    @Override
    public List<ElderlyChronicDisease> getElderlyDiseases(Long elderlyId) {
        return elderlyChronicDiseaseMapper.selectByElderlyId(elderlyId);
    }
}
