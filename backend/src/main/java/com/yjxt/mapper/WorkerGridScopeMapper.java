package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.WorkerGridScope;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WorkerGridScopeMapper extends BaseMapper<WorkerGridScope> {

    @Select("SELECT * FROM worker_grid_scope WHERE worker_id = #{workerId} AND status = 1 AND deleted = 0")
    List<WorkerGridScope> selectActiveByWorkerId(@Param("workerId") Long workerId);
}
