package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.MedicalOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 医嘱 Mapper
 */
@Mapper
public interface MedicalOrderMapper extends BaseMapper<MedicalOrder> {
    
    /**
     * 分页查询医嘱列表（包含关联信息）
     */
    @Select("<script>" +
            "SELECT mo.*, ei.name as elderly_name, su.real_name as doctor_name " +
            "FROM medical_order mo " +
            "LEFT JOIN elderly_info ei ON mo.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON mo.doctor_id = su.id " +
            "WHERE mo.deleted = 0 " +
            "<if test='elderlyId != null'> AND mo.elderly_id = #{elderlyId}</if>" +
            "<if test='doctorId != null'> AND mo.doctor_id = #{doctorId}</if>" +
            "<if test='orderType != null'> AND mo.order_type = #{orderType}</if>" +
            "<if test='status != null'> AND mo.status = #{status}</if>" +
            "ORDER BY mo.create_time DESC" +
            "</script>")
    Page<MedicalOrder> selectPageWithDetail(Page<MedicalOrder> page, 
                                             @Param("elderlyId") Long elderlyId,
                                             @Param("doctorId") Long doctorId,
                                             @Param("orderType") Integer orderType,
                                             @Param("status") Integer status);
    
    /**
     * 根据ID查询医嘱详情（包含关联信息）
     */
    @Select("SELECT mo.*, ei.name as elderly_name, su.real_name as doctor_name " +
            "FROM medical_order mo " +
            "LEFT JOIN elderly_info ei ON mo.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON mo.doctor_id = su.id " +
            "WHERE mo.id = #{id} AND mo.deleted = 0")
    MedicalOrder selectDetailById(@Param("id") Long id);
    
    /**
     * 根据患者ID查询医嘱列表
     */
    @Select("SELECT mo.*, ei.name as elderly_name, su.real_name as doctor_name " +
            "FROM medical_order mo " +
            "LEFT JOIN elderly_info ei ON mo.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON mo.doctor_id = su.id " +
            "WHERE mo.elderly_id = #{elderlyId} AND mo.deleted = 0 " +
            "ORDER BY mo.create_time DESC")
    List<MedicalOrder> selectByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 根据患者ID查询有效医嘱列表
     */
    @Select("SELECT mo.*, ei.name as elderly_name, su.real_name as doctor_name " +
            "FROM medical_order mo " +
            "LEFT JOIN elderly_info ei ON mo.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON mo.doctor_id = su.id " +
            "WHERE mo.elderly_id = #{elderlyId} AND mo.status IN (0, 1) AND mo.deleted = 0 " +
            "ORDER BY mo.create_time DESC")
    List<MedicalOrder> selectActiveByElderlyId(@Param("elderlyId") Long elderlyId);
}
