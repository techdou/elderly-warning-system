package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.Referral;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 转诊 Mapper
 */
@Mapper
public interface ReferralMapper extends BaseMapper<Referral> {
    
    /**
     * 根据老年人ID查询转诊记录
     */
    @Select("SELECT * FROM referral WHERE elderly_id = #{elderlyId} AND deleted = 0 ORDER BY referral_time DESC")
    List<Referral> selectByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 根据医生ID查询转诊记录
     */
    @Select("SELECT * FROM referral WHERE doctor_id = #{doctorId} AND deleted = 0 ORDER BY referral_time DESC")
    List<Referral> selectByDoctorId(@Param("doctorId") Long doctorId);
}
