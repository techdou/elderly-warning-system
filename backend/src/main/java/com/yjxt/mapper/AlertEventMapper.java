package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.AlertEvent;
import org.apache.ibatis.annotations.Mapper;

/**
 * 预警事件 Mapper
 */
@Mapper
public interface AlertEventMapper extends BaseMapper<AlertEvent> {
}
