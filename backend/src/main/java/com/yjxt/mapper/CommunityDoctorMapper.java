package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.CommunityDoctor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 社区医生关联 Mapper
 */
@Mapper
public interface CommunityDoctorMapper extends BaseMapper<CommunityDoctor> {
    
    /**
     * 根据社区ID查找签约医生列表
     * @param communityId 社区ID
     * @return 医生列表
     */
    @Select("SELECT cd.*, u.real_name as doctor_name, u.phone as doctor_phone, gc.name as community_name " +
            "FROM community_doctor cd " +
            "LEFT JOIN sys_user u ON cd.doctor_user_id = u.id " +
            "LEFT JOIN grid_community gc ON cd.community_id = gc.id " +
            "WHERE cd.community_id = #{communityId} AND cd.status = 1 AND cd.deleted = 0 " +
            "ORDER BY cd.is_primary DESC")
    List<CommunityDoctor> selectByCommunityId(@Param("communityId") Long communityId);
    
    /**
     * 根据社区ID查找主责医生
     * @param communityId 社区ID
     * @return 主责医生
     */
    @Select("SELECT cd.*, u.real_name as doctor_name, u.phone as doctor_phone " +
            "FROM community_doctor cd " +
            "LEFT JOIN sys_user u ON cd.doctor_user_id = u.id " +
            "WHERE cd.community_id = #{communityId} AND cd.is_primary = 1 AND cd.status = 1 AND cd.deleted = 0 " +
            "LIMIT 1")
    CommunityDoctor selectPrimaryDoctorByCommunityId(@Param("communityId") Long communityId);
    
    /**
     * 根据社区ID查找任意一个可用医生（当没有主责医生时使用）
     * @param communityId 社区ID
     * @return 医生
     */
    @Select("SELECT cd.*, u.real_name as doctor_name, u.phone as doctor_phone " +
            "FROM community_doctor cd " +
            "LEFT JOIN sys_user u ON cd.doctor_user_id = u.id " +
            "WHERE cd.community_id = #{communityId} AND cd.status = 1 AND cd.deleted = 0 " +
            "ORDER BY cd.is_primary DESC " +
            "LIMIT 1")
    CommunityDoctor selectAnyDoctorByCommunityId(@Param("communityId") Long communityId);
    
    /**
     * 根据医生用户ID查询其负责的社区列表
     * @param doctorUserId 医生用户ID
     * @return 社区医生关联列表
     */
    @Select("SELECT cd.*, gc.name as community_name " +
            "FROM community_doctor cd " +
            "LEFT JOIN grid_community gc ON cd.community_id = gc.id " +
            "WHERE cd.doctor_user_id = #{doctorUserId} AND cd.status = 1 AND cd.deleted = 0")
    List<CommunityDoctor> selectByDoctorUserId(@Param("doctorUserId") Long doctorUserId);
}
