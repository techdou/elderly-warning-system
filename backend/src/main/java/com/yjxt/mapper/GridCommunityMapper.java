package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.GridCommunity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 社区网格 Mapper
 */
@Mapper
public interface GridCommunityMapper extends BaseMapper<GridCommunity> {
    
    /**
     * 获取子节点列表
     */
    @Select("SELECT * FROM grid_community WHERE parent_id = #{parentId} AND deleted = 0 ORDER BY sort_order")
    List<GridCommunity> selectByParentId(@Param("parentId") Long parentId);
    
    /**
     * 获取所有根节点
     */
    @Select("SELECT * FROM grid_community WHERE (parent_id IS NULL OR parent_id = 0) AND deleted = 0 ORDER BY sort_order")
    List<GridCommunity> selectRoots();
}
