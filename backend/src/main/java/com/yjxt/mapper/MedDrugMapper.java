package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.MedDrug;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 药品信息 Mapper
 */
@Mapper
public interface MedDrugMapper extends BaseMapper<MedDrug> {

    /**
     * 分页查询药品列表
     */
    @Select("<script>" +
            "SELECT * FROM med_drug WHERE deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "  AND (drug_name LIKE CONCAT('%', #{keyword}, '%') OR drug_code LIKE CONCAT('%', #{keyword}, '%') OR drug_alias LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='drugCategory != null and drugCategory != \"\"'>" +
            "  AND drug_category = #{drugCategory} " +
            "</if>" +
            "<if test='status != null'>" +
            "  AND status = #{status} " +
            "</if>" +
            "ORDER BY create_time DESC" +
            "</script>")
    Page<MedDrug> selectPageWithCondition(Page<MedDrug> page,
                                          @Param("keyword") String keyword,
                                          @Param("drugCategory") String drugCategory,
                                          @Param("status") Integer status);
}
