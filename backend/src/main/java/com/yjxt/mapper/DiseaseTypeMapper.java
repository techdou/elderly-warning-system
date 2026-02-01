package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.DiseaseType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 慢性病类型 Mapper
 */
@Mapper
public interface DiseaseTypeMapper extends BaseMapper<DiseaseType> {
    
    /**
     * 获取子节点列表
     */
    @Select("SELECT * FROM disease_type WHERE parent_id = #{parentId} AND deleted = 0 ORDER BY sort_order")
    List<DiseaseType> selectByParentId(@Param("parentId") Long parentId);
    
    /**
     * 获取所有根节点
     */
    @Select("SELECT * FROM disease_type WHERE (parent_id IS NULL OR parent_id = 0) AND deleted = 0 ORDER BY sort_order")
    List<DiseaseType> selectRoots();
}
