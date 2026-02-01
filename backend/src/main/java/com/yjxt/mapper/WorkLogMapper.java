package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.WorkLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 工作日志 Mapper
 */
@Mapper
public interface WorkLogMapper extends BaseMapper<WorkLog> {
    
    /**
     * 根据随访人员ID查询工作日志列表
     */
    @Select("SELECT wl.*, su.real_name as worker_name FROM work_log wl " +
            "LEFT JOIN sys_user su ON wl.worker_id = su.id " +
            "WHERE wl.worker_id = #{workerId} AND wl.deleted = 0 " +
            "ORDER BY wl.log_date DESC, wl.create_time DESC")
    List<WorkLog> selectByWorkerId(@Param("workerId") Long workerId);
    
    /**
     * 统计随访人员的日志数量
     */
    @Select("SELECT COUNT(*) FROM work_log WHERE worker_id = #{workerId} AND deleted = 0")
    Integer countByWorkerId(@Param("workerId") Long workerId);
    
    /**
     * 根据日期范围统计日志数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM work_log WHERE worker_id = #{workerId} AND deleted = 0 " +
            "<if test='startDate != null'> AND log_date &gt;= #{startDate}</if>" +
            "<if test='endDate != null'> AND log_date &lt;= #{endDate}</if>" +
            "</script>")
    Integer countByWorkerIdAndDateRange(@Param("workerId") Long workerId, 
                                        @Param("startDate") String startDate, 
                                        @Param("endDate") String endDate);
}
