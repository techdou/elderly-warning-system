package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.ConsultationMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 问诊消息 Mapper
 */
@Mapper
public interface ConsultationMessageMapper extends BaseMapper<ConsultationMessage> {
    
    /**
     * 根据问诊ID查询消息列表
     */
    @Select("SELECT cm.*, su.real_name as sender_name " +
            "FROM consultation_message cm " +
            "LEFT JOIN sys_user su ON cm.sender_id = su.id " +
            "WHERE cm.consultation_id = #{consultationId} AND cm.deleted = 0 " +
            "ORDER BY cm.send_time ASC")
    List<ConsultationMessage> selectByConsultationId(@Param("consultationId") Long consultationId);
}
