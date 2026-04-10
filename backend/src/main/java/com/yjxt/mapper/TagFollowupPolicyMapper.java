package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.TagFollowupPolicy;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TagFollowupPolicyMapper extends BaseMapper<TagFollowupPolicy> {

    @Select("SELECT * FROM tag_followup_policy WHERE tag_code = #{tagCode} AND status = 1 AND deleted = 0 LIMIT 1")
    TagFollowupPolicy selectActiveByTagCode(@Param("tagCode") String tagCode);
}
