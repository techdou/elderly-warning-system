package com.yjxt.service.impl;

import com.yjxt.entity.CommunityDoctor;
import com.yjxt.entity.ElderlyInfo;
import com.yjxt.mapper.CommunityDoctorMapper;
import com.yjxt.mapper.ElderlyInfoMapper;
import com.yjxt.service.CommunityDoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 社区医生关联服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommunityDoctorServiceImpl implements CommunityDoctorService {
    
    private final CommunityDoctorMapper communityDoctorMapper;
    private final ElderlyInfoMapper elderlyInfoMapper;
    
    @Override
    public List<CommunityDoctor> getByCommunityId(Long communityId) {
        return communityDoctorMapper.selectByCommunityId(communityId);
    }
    
    @Override
    public CommunityDoctor findDoctorForCommunity(Long communityId) {
        // 优先查找主责医生
        CommunityDoctor doctor = communityDoctorMapper.selectPrimaryDoctorByCommunityId(communityId);
        if (doctor != null) {
            return doctor;
        }
        // 没有主责医生，则返回任意一个可用医生
        return communityDoctorMapper.selectAnyDoctorByCommunityId(communityId);
    }
    
    @Override
    public Long matchDoctorForElderly(Long elderlyId) {
        if (elderlyId == null) {
            log.warn("matchDoctorForElderly: elderlyId is null");
            return null;
        }
        
        // 1. 查询老年人信息，获取其所属社区
        ElderlyInfo elderly = elderlyInfoMapper.selectById(elderlyId);
        if (elderly == null) {
            log.warn("matchDoctorForElderly: elderly not found, elderlyId={}", elderlyId);
            return null;
        }
        
        Long communityId = elderly.getCommunityId();
        if (communityId == null) {
            log.warn("matchDoctorForElderly: elderly has no community, elderlyId={}", elderlyId);
            return null;
        }
        
        // 2. 根据社区ID查找签约医生
        CommunityDoctor doctor = findDoctorForCommunity(communityId);
        if (doctor == null) {
            log.warn("matchDoctorForElderly: no doctor found for community, elderlyId={}, communityId={}", 
                    elderlyId, communityId);
            return null;
        }
        
        log.info("matchDoctorForElderly: matched doctor, elderlyId={}, communityId={}, doctorUserId={}", 
                elderlyId, communityId, doctor.getDoctorUserId());
        return doctor.getDoctorUserId();
    }
    
    @Override
    public List<CommunityDoctor> getByDoctorUserId(Long doctorUserId) {
        return communityDoctorMapper.selectByDoctorUserId(doctorUserId);
    }
    
    @Override
    public void add(CommunityDoctor communityDoctor) {
        communityDoctorMapper.insert(communityDoctor);
    }
    
    @Override
    public void delete(Long id) {
        communityDoctorMapper.deleteById(id);
    }
}
