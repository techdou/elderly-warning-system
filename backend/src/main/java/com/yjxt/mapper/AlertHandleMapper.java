package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.AlertHandle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 预警处置 Mapper
 */
@Mapper
public interface AlertHandleMapper extends BaseMapper<AlertHandle> {
    
    /**
     * 根据预警事件ID查询处置记录列表
     */
    @Select("SELECT * FROM alert_handle WHERE alert_id = #{alertId} AND deleted = 0 ORDER BY handle_time DESC")
    List<AlertHandle> selectByAlertId(@Param("alertId") Long alertId);
    
    /**
     * 根据处理人ID查询处置记录列表
     */
    @Select("SELECT * FROM alert_handle WHERE handler_id = #{handlerId} AND deleted = 0 ORDER BY handle_time DESC")
    List<AlertHandle> selectByHandlerId(@Param("handlerId") Long handlerId);
}
