package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.FollowupTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 随访任务 Mapper
 */
@Mapper
public interface FollowupTaskMapper extends BaseMapper<FollowupTask> {
    
    /**
     * 根据随访人员ID查询任务列表
     */
    @Select("SELECT * FROM followup_task WHERE worker_id = #{workerId} AND deleted = 0 ORDER BY plan_time DESC")
    List<FollowupTask> selectByWorkerId(@Param("workerId") Long workerId);
    
    /**
     * 根据老年人ID查询任务列表
     */
    @Select("SELECT * FROM followup_task WHERE elderly_id = #{elderlyId} AND deleted = 0 ORDER BY plan_time DESC")
    List<FollowupTask> selectByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 根据随访人员ID查询待执行的任务列表
     */
    @Select("SELECT * FROM followup_task WHERE worker_id = #{workerId} AND status IN (0, 1) AND deleted = 0 ORDER BY plan_time ASC")
    List<FollowupTask> selectPendingByWorkerId(@Param("workerId") Long workerId);
    
    /**
     * 统计随访人员的任务数量
     */
    @Select("SELECT COUNT(*) FROM followup_task WHERE worker_id = #{workerId} AND status = #{status} AND deleted = 0")
    Integer countByWorkerIdAndStatus(@Param("workerId") Long workerId, @Param("status") Integer status);
}
