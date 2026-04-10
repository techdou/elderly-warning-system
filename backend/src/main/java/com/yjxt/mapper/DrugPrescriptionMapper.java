package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.DrugPrescription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 处方单 Mapper
 */
@Mapper
public interface DrugPrescriptionMapper extends BaseMapper<DrugPrescription> {

    /**
     * 分页查询处方列表（含患者姓名和医生姓名）
     */
    @Select("<script>" +
            "SELECT dp.*, ei.name AS elderly_name, su.real_name AS doctor_name " +
            "FROM drug_prescription dp " +
            "LEFT JOIN elderly_info ei ON dp.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON dp.doctor_id = su.id " +
            "WHERE dp.deleted = 0 " +
            "<if test='elderlyId != null'> AND dp.elderly_id = #{elderlyId} </if>" +
            "<if test='doctorId != null'> AND dp.doctor_id = #{doctorId} </if>" +
            "<if test='status != null'> AND dp.status = #{status} </if>" +
            "ORDER BY dp.issue_time DESC" +
            "</script>")
    Page<DrugPrescription> selectPageWithDetail(Page<DrugPrescription> page,
                                                @Param("elderlyId") Long elderlyId,
                                                @Param("doctorId") Long doctorId,
                                                @Param("status") Integer status);

    /**
     * 查询患者的处方列表
     */
    @Select("SELECT dp.*, ei.name AS elderly_name, su.real_name AS doctor_name " +
            "FROM drug_prescription dp " +
            "LEFT JOIN elderly_info ei ON dp.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON dp.doctor_id = su.id " +
            "WHERE dp.elderly_id = #{elderlyId} AND dp.deleted = 0 " +
            "ORDER BY dp.issue_time DESC")
    List<DrugPrescription> selectByElderlyId(@Param("elderlyId") Long elderlyId);

    /**
     * 查询处方详情（含关联信息）
     */
    @Select("SELECT dp.*, ei.name AS elderly_name, su.real_name AS doctor_name " +
            "FROM drug_prescription dp " +
            "LEFT JOIN elderly_info ei ON dp.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON dp.doctor_id = su.id " +
            "WHERE dp.id = #{id} AND dp.deleted = 0")
    DrugPrescription selectDetailById(@Param("id") Long id);
}
