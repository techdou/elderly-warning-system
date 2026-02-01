package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.SymptomRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 症状记录 Mapper
 */
@Mapper
public interface SymptomRecordMapper extends BaseMapper<SymptomRecord> {
    
    /**
     * 根据老年人ID查询症状记录列表
     */
    @Select("SELECT * FROM symptom_record WHERE elderly_id = #{elderlyId} AND deleted = 0 ORDER BY onset_time DESC")
    List<SymptomRecord> selectByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 根据老年人ID和天数查询最近的症状记录
     */
    @Select("SELECT * FROM symptom_record WHERE elderly_id = #{elderlyId} AND onset_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) AND deleted = 0 ORDER BY onset_time DESC")
    List<SymptomRecord> selectRecentByElderlyId(@Param("elderlyId") Long elderlyId, @Param("days") Integer days);
}
