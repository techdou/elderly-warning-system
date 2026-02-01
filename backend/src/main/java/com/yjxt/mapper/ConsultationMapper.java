package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.Consultation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 问诊 Mapper
 */
@Mapper
public interface ConsultationMapper extends BaseMapper<Consultation> {
    
    /**
     * 根据ID查询问诊详情（包含关联信息）
     */
    @Select("SELECT c.*, ei.name as elderly_name, " +
            "f.real_name as family_name, d.real_name as doctor_name " +
            "FROM consultation c " +
            "LEFT JOIN elderly_info ei ON c.elderly_id = ei.id " +
            "LEFT JOIN sys_user f ON c.family_id = f.id " +
            "LEFT JOIN sys_user d ON c.doctor_id = d.id " +
            "WHERE c.id = #{id} AND c.deleted = 0")
    Consultation selectDetailById(@Param("id") Long id);
    
    /**
     * 根据家属ID查询问诊列表
     */
    @Select("SELECT c.*, ei.name as elderly_name, d.real_name as doctor_name " +
            "FROM consultation c " +
            "LEFT JOIN elderly_info ei ON c.elderly_id = ei.id " +
            "LEFT JOIN sys_user d ON c.doctor_id = d.id " +
            "WHERE c.family_id = #{familyId} AND c.deleted = 0 " +
            "ORDER BY c.create_time DESC")
    List<Consultation> selectByFamilyId(@Param("familyId") Long familyId);
    
    /**
     * 根据医生ID查询问诊列表
     */
    @Select("SELECT c.*, ei.name as elderly_name, f.real_name as family_name " +
            "FROM consultation c " +
            "LEFT JOIN elderly_info ei ON c.elderly_id = ei.id " +
            "LEFT JOIN sys_user f ON c.family_id = f.id " +
            "WHERE c.doctor_id = #{doctorId} AND c.deleted = 0 " +
            "ORDER BY c.create_time DESC")
    List<Consultation> selectByDoctorId(@Param("doctorId") Long doctorId);
    
    /**
     * 分页查询问诊列表（带关联信息）
     */
    @Select("<script>" +
            "SELECT c.*, ei.name as elderly_name, ei.birth_date as elderly_birth_date, " +
            "f.real_name as family_name, d.real_name as doctor_name " +
            "FROM consultation c " +
            "LEFT JOIN elderly_info ei ON c.elderly_id = ei.id " +
            "LEFT JOIN sys_user f ON c.family_id = f.id " +
            "LEFT JOIN sys_user d ON c.doctor_id = d.id " +
            "WHERE c.deleted = 0 " +
            "<if test='familyId != null'> AND c.family_id = #{familyId} </if>" +
            "<if test='doctorId != null'> AND c.doctor_id = #{doctorId} </if>" +
            "<if test='elderlyId != null'> AND c.elderly_id = #{elderlyId} </if>" +
            "<if test='status != null'> AND c.status = #{status} </if>" +
            "ORDER BY c.create_time DESC" +
            "</script>")
    Page<Consultation> selectPageWithDetails(Page<Consultation> page,
                                             @Param("familyId") Long familyId,
                                             @Param("doctorId") Long doctorId,
                                             @Param("elderlyId") Long elderlyId,
                                             @Param("status") Integer status);
}
