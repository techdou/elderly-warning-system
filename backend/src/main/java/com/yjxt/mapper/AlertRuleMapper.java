package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.AlertRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 预警规则 Mapper
 */
@Mapper
public interface AlertRuleMapper extends BaseMapper<AlertRule> {
    
    /**
     * 根据指标查询启用的规则列表
     */
    @Select("SELECT * FROM alert_rule WHERE indicator = #{indicator} AND status = 1 AND deleted = 0 ORDER BY priority DESC")
    List<AlertRule> selectByIndicator(@Param("indicator") String indicator);
    
    /**
     * 查询所有启用的规则
     */
    @Select("SELECT * FROM alert_rule WHERE status = 1 AND deleted = 0 ORDER BY priority DESC")
    List<AlertRule> selectAllActive();
    
    /**
     * 根据疾病类型ID查询预警规则
     */
    @Select("SELECT * FROM alert_rule WHERE disease_type_id = #{diseaseTypeId} AND deleted = 0 ORDER BY priority DESC")
    List<AlertRule> selectByDiseaseTypeId(@Param("diseaseTypeId") Long diseaseTypeId);
}
