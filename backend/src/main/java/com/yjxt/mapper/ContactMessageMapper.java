package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.ContactMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 家属沟通消息 Mapper
 */
@Mapper
public interface ContactMessageMapper extends BaseMapper<ContactMessage> {
}
