package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.ElderlyChronicDisease;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 老年人慢性病关联 Mapper
 */
@Mapper
public interface ElderlyChronicDiseaseMapper extends BaseMapper<ElderlyChronicDisease> {
    
    /**
     * 根据老年人ID查询慢性病列表
     */
    @Select("SELECT * FROM elderly_chronic_disease WHERE elderly_id = #{elderlyId} AND deleted = 0")
    List<ElderlyChronicDisease> selectByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 根据慢性病类型ID查询关联列表
     */
    @Select("SELECT * FROM elderly_chronic_disease WHERE disease_type_id = #{diseaseTypeId} AND deleted = 0")
    List<ElderlyChronicDisease> selectByDiseaseTypeId(@Param("diseaseTypeId") Long diseaseTypeId);
}
