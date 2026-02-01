package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.MedicationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用药记录 Mapper
 */
@Mapper
public interface MedicationRecordMapper extends BaseMapper<MedicationRecord> {
    
    /**
     * 根据老年人ID查询用药记录列表
     */
    @Select("SELECT * FROM medication_record WHERE elderly_id = #{elderlyId} AND deleted = 0 ORDER BY create_time DESC")
    List<MedicationRecord> selectByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 根据老年人ID查询当前使用中的用药记录
     */
    @Select("SELECT * FROM medication_record WHERE elderly_id = #{elderlyId} AND status = 1 AND deleted = 0 ORDER BY create_time DESC")
    List<MedicationRecord> selectActiveByElderlyId(@Param("elderlyId") Long elderlyId);
}
