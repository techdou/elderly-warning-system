package com.yjxt.service;

import com.yjxt.entity.CommunityDoctor;

import java.util.List;

/**
 * 社区医生关联服务接口
 */
public interface CommunityDoctorService {
    
    /**
     * 根据社区ID查找签约医生列表
     */
    List<CommunityDoctor> getByCommunityId(Long communityId);
    
    /**
     * 根据社区ID查找主责医生，如果没有主责医生则返回任意一个可用医生
     */
    CommunityDoctor findDoctorForCommunity(Long communityId);
    
    /**
     * 根据老年人ID自动匹配医生
     * 匹配逻辑：老年人所属社区 -> 社区签约医生（优先主责医生）
     * @param elderlyId 老年人ID
     * @return 匹配到的医生用户ID，如果无法匹配返回null
     */
    Long matchDoctorForElderly(Long elderlyId);
    
    /**
     * 根据医生用户ID查询其负责的社区列表
     */
    List<CommunityDoctor> getByDoctorUserId(Long doctorUserId);
    
    /**
     * 新增社区医生关联
     */
    void add(CommunityDoctor communityDoctor);
    
    /**
     * 删除社区医生关联
     */
    void delete(Long id);
}
