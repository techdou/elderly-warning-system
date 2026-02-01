package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.FamilyBinding;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 家属绑定 Mapper
 */
@Mapper
public interface FamilyBindingMapper extends BaseMapper<FamilyBinding> {
    
    /**
     * 根据家属用户ID查询绑定列表
     */
    @Select("SELECT * FROM family_binding WHERE family_user_id = #{familyUserId} AND status = 1 AND deleted = 0")
    List<FamilyBinding> selectByFamilyUserId(@Param("familyUserId") Long familyUserId);
    
    /**
     * 根据老年人ID查询绑定列表
     */
    @Select("SELECT * FROM family_binding WHERE elderly_id = #{elderlyId} AND status = 1 AND deleted = 0")
    List<FamilyBinding> selectByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 查询家属与老年人的绑定关系
     */
    @Select("SELECT * FROM family_binding WHERE family_user_id = #{familyUserId} AND elderly_id = #{elderlyId} AND deleted = 0")
    FamilyBinding selectByFamilyAndElderly(@Param("familyUserId") Long familyUserId, @Param("elderlyId") Long elderlyId);
}
