package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.DictData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 数据字典 Mapper
 */
@Mapper
public interface DictDataMapper extends BaseMapper<DictData> {

    /**
     * 根据父级ID查询子字典
     */
    @Select("SELECT * FROM dict_data WHERE parent_id = #{parentId} AND deleted = 0 ORDER BY sort_order ASC")
    List<DictData> selectByParentId(@Param("parentId") Long parentId);

    /**
     * 根据字典类型查询启用的字典数据列表
     */
    @Select("SELECT * FROM dict_data WHERE dict_type = #{dictType} AND status = 1 AND deleted = 0 ORDER BY sort_order ASC")
    List<DictData> selectByDictType(@Param("dictType") String dictType);

    /**
     * 根据字典类型和字典值查询
     */
    @Select("SELECT * FROM dict_data WHERE dict_type = #{dictType} AND dict_value = #{dictValue} AND deleted = 0")
    DictData selectByTypeAndValue(@Param("dictType") String dictType, @Param("dictValue") String dictValue);

    /**
     * 查询所有启用的字典类型
     */
    @Select("SELECT DISTINCT dict_type FROM dict_data WHERE status = 1 AND deleted = 0 ORDER BY dict_type ASC")
    List<String> selectAllDictTypes();
}
