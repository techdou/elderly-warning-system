package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.FollowupRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 随访记录 Mapper
 */
@Mapper
public interface FollowupRecordMapper extends BaseMapper<FollowupRecord> {
    
    /**
     * 根据随访任务ID查询随访记录
     */
    @Select("SELECT * FROM followup_record WHERE task_id = #{taskId} AND deleted = 0")
    FollowupRecord selectByTaskId(@Param("taskId") Long taskId);
    
    /**
     * 根据老年人ID查询随访记录列表
     */
    @Select("SELECT * FROM followup_record WHERE elderly_id = #{elderlyId} AND deleted = 0 ORDER BY followup_time DESC")
    List<FollowupRecord> selectByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 根据随访人员ID查询随访记录列表
     */
    @Select("SELECT * FROM followup_record WHERE worker_id = #{workerId} AND deleted = 0 ORDER BY followup_time DESC")
    List<FollowupRecord> selectByWorkerId(@Param("workerId") Long workerId);
    
    /**
     * 统计随访人员在指定时间范围内的随访次数
     */
    @Select("SELECT COUNT(*) FROM followup_record WHERE worker_id = #{workerId} AND followup_time >= #{startTime} AND followup_time <= #{endTime} AND deleted = 0")
    Integer countByWorkerIdAndTimeRange(@Param("workerId") Long workerId, @Param("startTime") String startTime, @Param("endTime") String endTime);
}
