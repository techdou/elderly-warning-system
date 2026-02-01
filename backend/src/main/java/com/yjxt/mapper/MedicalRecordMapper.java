package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.MedicalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 诊疗记录 Mapper
 */
@Mapper
public interface MedicalRecordMapper extends BaseMapper<MedicalRecord> {
    
    /**
     * 分页查询诊疗记录列表（包含关联信息）
     */
    @Select("<script>" +
            "SELECT mr.*, ei.name as elderly_name, su.real_name as doctor_name " +
            "FROM medical_record mr " +
            "LEFT JOIN elderly_info ei ON mr.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON mr.doctor_id = su.id " +
            "WHERE mr.deleted = 0 " +
            "<if test='elderlyId != null'> AND mr.elderly_id = #{elderlyId}</if>" +
            "<if test='doctorId != null'> AND mr.doctor_id = #{doctorId}</if>" +
            "<if test='recordType != null'> AND mr.record_type = #{recordType}</if>" +
            "<if test='status != null'> AND mr.status = #{status}</if>" +
            "ORDER BY mr.visit_time DESC" +
            "</script>")
    Page<MedicalRecord> selectPageWithDetail(Page<MedicalRecord> page,
                                              @Param("elderlyId") Long elderlyId,
                                              @Param("doctorId") Long doctorId,
                                              @Param("recordType") Integer recordType,
                                              @Param("status") Integer status);
    
    /**
     * 根据ID查询诊疗记录详情（包含关联信息）
     */
    @Select("SELECT mr.*, ei.name as elderly_name, su.real_name as doctor_name " +
            "FROM medical_record mr " +
            "LEFT JOIN elderly_info ei ON mr.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON mr.doctor_id = su.id " +
            "WHERE mr.id = #{id} AND mr.deleted = 0")
    MedicalRecord selectDetailById(@Param("id") Long id);
    
    /**
     * 根据患者ID查询诊疗记录列表
     */
    @Select("SELECT mr.*, ei.name as elderly_name, su.real_name as doctor_name " +
            "FROM medical_record mr " +
            "LEFT JOIN elderly_info ei ON mr.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON mr.doctor_id = su.id " +
            "WHERE mr.elderly_id = #{elderlyId} AND mr.deleted = 0 " +
            "ORDER BY mr.visit_time DESC")
    List<MedicalRecord> selectByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 根据医生ID查询诊疗记录列表
     */
    @Select("SELECT mr.*, ei.name as elderly_name, su.real_name as doctor_name " +
            "FROM medical_record mr " +
            "LEFT JOIN elderly_info ei ON mr.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON mr.doctor_id = su.id " +
            "WHERE mr.doctor_id = #{doctorId} AND mr.deleted = 0 " +
            "ORDER BY mr.visit_time DESC")
    List<MedicalRecord> selectByDoctorId(@Param("doctorId") Long doctorId);
}
