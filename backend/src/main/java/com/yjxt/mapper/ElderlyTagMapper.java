package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.ElderlyTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ElderlyTagMapper extends BaseMapper<ElderlyTag> {

    @Select("SELECT * FROM elderly_tag WHERE elderly_id = #{elderlyId} AND status = 1 AND deleted = 0")
    List<ElderlyTag> selectActiveByElderlyId(@Param("elderlyId") Long elderlyId);
}
