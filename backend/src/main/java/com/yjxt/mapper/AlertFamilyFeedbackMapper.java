package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.AlertFamilyFeedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 家属反馈 Mapper
 */
@Mapper
public interface AlertFamilyFeedbackMapper extends BaseMapper<AlertFamilyFeedback> {
    
    /**
     * 根据预警ID查询反馈列表
     */
    @Select("SELECT * FROM alert_family_feedback WHERE alert_id = #{alertId} AND deleted = 0 ORDER BY feedback_time DESC")
    List<AlertFamilyFeedback> selectByAlertId(@Param("alertId") Long alertId);
    
    /**
     * 根据家属用户ID查询反馈列表
     */
    @Select("SELECT * FROM alert_family_feedback WHERE family_user_id = #{familyUserId} AND deleted = 0 ORDER BY feedback_time DESC")
    List<AlertFamilyFeedback> selectByFamilyUserId(@Param("familyUserId") Long familyUserId);
}
