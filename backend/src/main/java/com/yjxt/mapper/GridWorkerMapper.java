package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.GridWorker;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 网格员 Mapper
 */
@Mapper
public interface GridWorkerMapper extends BaseMapper<GridWorker> {
    
    /**
     * 根据用户ID查询网格员
     */
    @Select("SELECT * FROM grid_worker WHERE user_id = #{userId} AND deleted = 0 LIMIT 1")
    GridWorker selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据社区ID查询网格员列表
     */
    @Select("SELECT * FROM grid_worker WHERE community_id = #{communityId} AND deleted = 0")
    List<GridWorker> selectByCommunityId(@Param("communityId") Long communityId);
}
