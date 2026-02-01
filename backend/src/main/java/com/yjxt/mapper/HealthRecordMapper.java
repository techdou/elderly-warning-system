package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.HealthRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 健康记录 Mapper
 */
@Mapper
public interface HealthRecordMapper extends BaseMapper<HealthRecord> {
    
    /**
     * 获取老年人最新的健康记录
     */
    @Select("SELECT * FROM health_record WHERE elderly_id = #{elderlyId} AND deleted = 0 ORDER BY record_time DESC LIMIT 1")
    HealthRecord selectLatestByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 获取老年人指定天数内的健康记录
     */
    @Select("SELECT * FROM health_record WHERE elderly_id = #{elderlyId} AND deleted = 0 " +
            "AND record_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) ORDER BY record_time ASC")
    List<HealthRecord> selectByElderlyIdAndDays(@Param("elderlyId") Long elderlyId, @Param("days") Integer days);
}
