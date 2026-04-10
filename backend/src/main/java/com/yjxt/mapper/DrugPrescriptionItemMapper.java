package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.DrugPrescriptionItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 处方药品明细 Mapper
 */
@Mapper
public interface DrugPrescriptionItemMapper extends BaseMapper<DrugPrescriptionItem> {

    /**
     * 根据处方ID查询明细列表
     */
    @Select("SELECT * FROM drug_prescription_item WHERE prescription_id = #{prescriptionId} AND deleted = 0 ORDER BY id ASC")
    List<DrugPrescriptionItem> selectByPrescriptionId(@Param("prescriptionId") Long prescriptionId);
}
