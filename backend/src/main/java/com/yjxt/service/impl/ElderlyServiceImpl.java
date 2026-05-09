package com.yjxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.dto.GridElderlyVO;
import com.yjxt.entity.*;
import com.yjxt.mapper.*;
import com.yjxt.service.ElderlyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
    private final DiseaseTypeMapper diseaseTypeMapper;
    private final FollowupRecordMapper followupRecordMapper;
    private final AlertEventMapper alertEventMapper;
    private final ElderlyTagMapper elderlyTagMapper;
    
    // ========== 老年人档案相关 ==========
    
    @Override
    public Page<ElderlyInfo> getElderlyPage(Page<ElderlyInfo> page, String name, Long communityId, Long gridWorkerId, String personType, Integer status) {
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, ElderlyInfo::getName, name)
               .eq(communityId != null, ElderlyInfo::getCommunityId, communityId)
               .eq(gridWorkerId != null, ElderlyInfo::getGridWorkerId, gridWorkerId)
               .eq(personType != null && !personType.isEmpty(), ElderlyInfo::getPersonType, personType)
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
    @Transactional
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
        syncMentalTags(elderly);
    }

    @Override
    @Transactional
    public void updateElderly(ElderlyInfo elderly) {
        elderlyInfoMapper.updateById(elderly);
        syncMentalTags(elderly);
    }
    
    @Override
    @Transactional
    public void deleteElderly(Long id) {
        elderlyInfoMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void syncMentalTags(Long elderlyId) {
        ElderlyInfo elderly = elderlyInfoMapper.selectById(elderlyId);
        if (elderly != null) {
            syncMentalTags(elderly);
        }
    }
    
    @Override
    public Page<ElderlyInfo> getElderlyByGridWorker(Page<ElderlyInfo> page, Long userId) {
        // 通过用户ID找到网格员ID
        LambdaQueryWrapper<GridWorker> gwWrapper = new LambdaQueryWrapper<>();
        gwWrapper.eq(GridWorker::getUserId, userId)
                 .eq(GridWorker::getDeleted, 0)
                 .last("LIMIT 1");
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
    public Page<ElderlyInfo> getElderlyPageByCommunity(Page<ElderlyInfo> page, Long communityId, String name, String personType, Integer status) {
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ElderlyInfo::getCommunityId, communityId)
               .like(name != null && !name.isEmpty(), ElderlyInfo::getName, name)
               .eq(personType != null && !personType.isEmpty(), ElderlyInfo::getPersonType, personType)
               .eq(status != null, ElderlyInfo::getStatus, status)
               .orderByDesc(ElderlyInfo::getCreateTime);
        Page<ElderlyInfo> result = elderlyInfoMapper.selectPage(page, wrapper);
        fillCommunityNames(result.getRecords());
        return result;
    }
    
    @Override
    public Page<ElderlyInfo> getElderlyPageByGridWorker(Page<ElderlyInfo> page, Long gridWorkerId, String name, String personType, Integer status) {
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ElderlyInfo::getGridWorkerId, gridWorkerId)
               .like(name != null && !name.isEmpty(), ElderlyInfo::getName, name)
               .eq(personType != null && !personType.isEmpty(), ElderlyInfo::getPersonType, personType)
               .eq(status != null, ElderlyInfo::getStatus, status)
               .orderByDesc(ElderlyInfo::getCreateTime);
        Page<ElderlyInfo> result = elderlyInfoMapper.selectPage(page, wrapper);
        fillCommunityNames(result.getRecords());
        return result;
    }
    
    @Override
    public Page<GridElderlyVO> getGridElderlyVOPageByCommunity(Page<GridElderlyVO> page, Long communityId, String name) {
        // 1. 查询基础老年人列表
        Page<ElderlyInfo> elderlyPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ElderlyInfo::getCommunityId, communityId)
               .like(name != null && !name.isEmpty(), ElderlyInfo::getName, name)
               .eq(ElderlyInfo::getStatus, 1)
               .orderByDesc(ElderlyInfo::getCreateTime);
        Page<ElderlyInfo> result = elderlyInfoMapper.selectPage(elderlyPage, wrapper);
        
        // 2. 转换为VO并填充扩展字段
        List<GridElderlyVO> voList = result.getRecords().stream()
                .map(this::convertToGridElderlyVO)
                .collect(Collectors.toList());
        
        // 3. 构造分页结果
        Page<GridElderlyVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }
    
    /**
     * 将ElderlyInfo转换为GridElderlyVO并填充扩展字段
     */
    private GridElderlyVO convertToGridElderlyVO(ElderlyInfo elderly) {
        GridElderlyVO vo = new GridElderlyVO();
        
        // 基础字段
        vo.setId(elderly.getId());
        vo.setName(elderly.getName());
        vo.setGender(elderly.getGender());
        vo.setBirthDate(elderly.getBirthDate());
        vo.setPhone(elderly.getPhone());
        vo.setEmergencyPhone(elderly.getEmergencyPhone());
        vo.setAddress(elderly.getAddress());
        vo.setCommunityId(elderly.getCommunityId());
        vo.setCreateTime(elderly.getCreateTime());
        
        // 计算年龄
        if (elderly.getBirthDate() != null) {
            vo.setAge(Period.between(elderly.getBirthDate(), LocalDate.now()).getYears());
        }
        
        // 获取社区名称
        if (elderly.getCommunityId() != null) {
            GridCommunity community = gridCommunityMapper.selectById(elderly.getCommunityId());
            if (community != null) {
                vo.setCommunityName(community.getName());
            }
        }
        
        // 获取慢性病列表
        List<String> diseases = getElderlyDiseaseNames(elderly.getId());
        vo.setDiseases(diseases);
        
        // 获取风险等级（从最新的预警事件获取）
        String riskLevel = getElderlyRiskLevel(elderly.getId());
        vo.setRiskLevel(riskLevel);
        
        // 获取最近随访时间
        LocalDate lastFollowup = getLastFollowupDate(elderly.getId());
        vo.setLastFollowup(lastFollowup);
        
        return vo;
    }
    
    /**
     * 获取老年人的慢性病名称列表
     */
    private List<String> getElderlyDiseaseNames(Long elderlyId) {
        List<ElderlyChronicDisease> chronicDiseases = elderlyChronicDiseaseMapper.selectByElderlyId(elderlyId);
        if (chronicDiseases == null || chronicDiseases.isEmpty()) {
            return new ArrayList<>();
        }
        
        return chronicDiseases.stream()
                .map(cd -> {
                    DiseaseType diseaseType = diseaseTypeMapper.selectById(cd.getDiseaseTypeId());
                    return diseaseType != null ? diseaseType.getName() : null;
                })
                .filter(name -> name != null)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取老年人的风险等级（从最近的预警事件）
     */
    private String getElderlyRiskLevel(Long elderlyId) {
        LambdaQueryWrapper<AlertEvent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlertEvent::getElderlyId, elderlyId)
               .orderByDesc(AlertEvent::getAlertTime)
               .last("LIMIT 1");
        
        AlertEvent latestAlert = alertEventMapper.selectOne(wrapper);
        if (latestAlert != null && latestAlert.getRiskLevel() != null) {
            return latestAlert.getRiskLevel();
        }
        
        // 如果没有预警记录，默认返回 "low"
        return "low";
    }
    
    /**
     * 获取最近一次随访时间
     */
    private LocalDate getLastFollowupDate(Long elderlyId) {
        LambdaQueryWrapper<FollowupRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FollowupRecord::getElderlyId, elderlyId)
               .orderByDesc(FollowupRecord::getFollowupTime)
               .last("LIMIT 1");
        
        FollowupRecord latestRecord = followupRecordMapper.selectOne(wrapper);
        if (latestRecord != null && latestRecord.getFollowupTime() != null) {
            return latestRecord.getFollowupTime().toLocalDate();
        }
        
        return null;
    }
    
    @Override
    public Page<ElderlyInfo> getElderlyPageByCommunities(Page<ElderlyInfo> page, String name, List<Long> communityIds, String personType, Integer status) {
        LambdaQueryWrapper<ElderlyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ElderlyInfo::getCommunityId, communityIds)
               .like(name != null && !name.isEmpty(), ElderlyInfo::getName, name)
               .eq(personType != null && !personType.isEmpty(), ElderlyInfo::getPersonType, personType)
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
               .eq(GridWorker::getDeleted, 0)
               .last("LIMIT 1");
        GridWorker worker = gridWorkerMapper.selectOne(wrapper);
        return worker != null ? worker.getId() : null;
    }
    
    // ========== 家属绑定相关 ==========
    
    @Override
    @Transactional
    public void bindFamily(Long elderlyId, Long familyUserId, String relationship, Integer isPrimary,
                           Integer canFillReport, Integer canReceiveAlert, Integer canViewMedicalOrder) {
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
            existing.setCanFillReport(canFillReport != null ? canFillReport : 1);
            existing.setCanReceiveAlert(canReceiveAlert != null ? canReceiveAlert : 1);
            existing.setCanViewMedicalOrder(canViewMedicalOrder != null ? canViewMedicalOrder : 1);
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
        binding.setCanFillReport(canFillReport != null ? canFillReport : 1);
        binding.setCanReceiveAlert(canReceiveAlert != null ? canReceiveAlert : 1);
        binding.setCanViewMedicalOrder(canViewMedicalOrder != null ? canViewMedicalOrder : 1);
        familyBindingMapper.insert(binding);
    }

    @Override
    public void updateFamilyAuthScope(Long elderlyId, Long familyUserId,
                                      Integer canFillReport, Integer canReceiveAlert, Integer canViewMedicalOrder) {
        FamilyBinding binding = familyBindingMapper.selectByFamilyAndElderly(familyUserId, elderlyId);
        if (binding == null || binding.getStatus() == null || binding.getStatus() != 1) {
            throw new RuntimeException("未找到有效绑定关系");
        }
        if (canFillReport != null) {
            binding.setCanFillReport(canFillReport);
        }
        if (canReceiveAlert != null) {
            binding.setCanReceiveAlert(canReceiveAlert);
        }
        if (canViewMedicalOrder != null) {
            binding.setCanViewMedicalOrder(canViewMedicalOrder);
        }
        familyBindingMapper.updateById(binding);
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

    // ========== 精神疾病标签联动 ==========

    /**
     * 严重程度 → 标签编码映射
     */
    private static final Map<Integer, String> SEVERITY_TAG_MAP = Map.of(
        1, "mental_mild",
        2, "mental_moderate",
        3, "mental_severe"
    );

    /**
     * 严重程度 → 标签名称映射
     */
    private static final Map<Integer, String> SEVERITY_TAG_NAME_MAP = Map.of(
        1, "精神障碍-轻度",
        2, "精神障碍-中度",
        3, "精神障碍-重度"
    );

    /**
     * 病种 → 标签编码映射
     */
    private static final Map<String, String> DISEASE_TAG_MAP = Map.of(
        "schizophrenia", "disease_schizophrenia",
        "bipolar", "disease_bipolar",
        "paranoid", "disease_paranoid",
        "schizoaffective", "disease_schizoaffective",
        "epilepsy", "disease_epilepsy",
        "retardation", "disease_retardation"
    );

    /**
     * 病种 → 标签名称映射
     */
    private static final Map<String, String> DISEASE_TAG_NAME_MAP = Map.of(
        "schizophrenia", "精神分裂症",
        "bipolar", "双相情感障碍",
        "paranoid", "偏执性精神病",
        "schizoaffective", "分裂情感障碍",
        "epilepsy", "癫痫所致精神障碍",
        "retardation", "精神发育迟滞"
    );

    /**
     * 自动同步精神疾病相关标签：
     * 1. 当 personType=mental_disorder 时自动创建 mental_disorder 基础标签
     * 2. 根据 severityLevel 自动创建 mental_mild/moderate/severe 标签
     * 3. 根据 mentalDisease 自动创建 disease_schizophrenia 等病种标签
     */
    private void syncMentalTags(ElderlyInfo elderly) {
        if (elderly.getId() == null) {
            return;
        }
        Long elderlyId = elderly.getId();

        // 当 personType 为精神障碍时，确保基础标签存在
        if ("mental_disorder".equals(elderly.getPersonType())) {
            ensureTag(elderlyId, "mental_disorder", "精神障碍");
            // 标记为重点人群
            if (!Integer.valueOf(1).equals(elderly.getKeyPerson())) {
                elderly.setKeyPerson(1);
                elderlyInfoMapper.updateById(elderly);
            }
        }

        // 根据严重程度同步标签
        if (elderly.getSeverityLevel() != null && elderly.getSeverityLevel() >= 1 && elderly.getSeverityLevel() <= 3) {
            // 先移除旧的严重程度标签
            removeTagsByPrefix(elderlyId, "mental_mild", "mental_moderate", "mental_severe");
            String tagCode = SEVERITY_TAG_MAP.get(elderly.getSeverityLevel());
            String tagName = SEVERITY_TAG_NAME_MAP.get(elderly.getSeverityLevel());
            ensureTag(elderlyId, tagCode, tagName);
        }

        // 根据病种同步标签
        if (elderly.getMentalDisease() != null && !elderly.getMentalDisease().isBlank()) {
            // 先移除旧的病种标签
            removeTagsByPrefix(elderlyId, "disease_schizophrenia", "disease_bipolar",
                    "disease_paranoid", "disease_schizoaffective", "disease_epilepsy", "disease_retardation");
            String tagCode = DISEASE_TAG_MAP.get(elderly.getMentalDisease());
            String tagName = DISEASE_TAG_NAME_MAP.get(elderly.getMentalDisease());
            if (tagCode != null) {
                ensureTag(elderlyId, tagCode, tagName);
            }
        }
    }

    /**
     * 确保标签存在，不存在则创建
     */
    private void ensureTag(Long elderlyId, String tagCode, String tagName) {
        LambdaQueryWrapper<ElderlyTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ElderlyTag::getElderlyId, elderlyId)
               .eq(ElderlyTag::getTagCode, tagCode)
               .eq(ElderlyTag::getStatus, 1);
        if (elderlyTagMapper.selectCount(wrapper) == 0) {
            ElderlyTag tag = new ElderlyTag();
            tag.setElderlyId(elderlyId);
            tag.setTagCode(tagCode);
            tag.setTagName(tagName);
            tag.setStatus(1);
            elderlyTagMapper.insert(tag);
        }
    }

    /**
     * 移除指定前缀的标签（用于同步替换）
     */
    private void removeTagsByPrefix(Long elderlyId, String... tagCodes) {
        for (String code : tagCodes) {
            LambdaQueryWrapper<ElderlyTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ElderlyTag::getElderlyId, elderlyId)
                   .eq(ElderlyTag::getTagCode, code);
            elderlyTagMapper.delete(wrapper);
        }
    }
}
