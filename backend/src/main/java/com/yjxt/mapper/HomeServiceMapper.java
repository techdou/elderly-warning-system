package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.HomeService;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 上门服务 Mapper
 */
@Mapper
public interface HomeServiceMapper extends BaseMapper<HomeService> {
    
    /**
     * 根据随访人员ID查询上门服务列表
     */
    @Select("SELECT hs.*, ei.name as elderly_name, ei.phone as elderly_phone, su.real_name as worker_name " +
            "FROM home_service hs " +
            "LEFT JOIN elderly_info ei ON hs.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON hs.worker_id = su.id " +
            "WHERE hs.worker_id = #{workerId} AND hs.deleted = 0 " +
            "ORDER BY hs.plan_time DESC")
    List<HomeService> selectByWorkerId(@Param("workerId") Long workerId);
    
    /**
     * 根据老年人ID查询上门服务列表
     */
    @Select("SELECT hs.*, ei.name as elderly_name, ei.phone as elderly_phone, su.real_name as worker_name " +
            "FROM home_service hs " +
            "LEFT JOIN elderly_info ei ON hs.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON hs.worker_id = su.id " +
            "WHERE hs.elderly_id = #{elderlyId} AND hs.deleted = 0 " +
            "ORDER BY hs.plan_time DESC")
    List<HomeService> selectByElderlyId(@Param("elderlyId") Long elderlyId);
    
    /**
     * 根据ID查询上门服务详情（包含关联信息）
     */
    @Select("SELECT hs.*, ei.name as elderly_name, ei.phone as elderly_phone, su.real_name as worker_name " +
            "FROM home_service hs " +
            "LEFT JOIN elderly_info ei ON hs.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON hs.worker_id = su.id " +
            "WHERE hs.id = #{id} AND hs.deleted = 0")
    HomeService selectDetailById(@Param("id") Long id);
    
    /**
     * 统计随访人员的上门服务数量
     */
    @Select("SELECT COUNT(*) FROM home_service WHERE worker_id = #{workerId} AND status = #{status} AND deleted = 0")
    Integer countByWorkerIdAndStatus(@Param("workerId") Long workerId, @Param("status") Integer status);
    
    /**
     * 统计随访人员的上门服务总数
     */
    @Select("SELECT COUNT(*) FROM home_service WHERE worker_id = #{workerId} AND deleted = 0")
    Integer countByWorkerId(@Param("workerId") Long workerId);

    /**
     * 分页查询上门服务列表（带关联信息）
     */
    IPage<HomeService> selectHomeServicePage(IPage<HomeService> page,
                                              @Param("workerId") Long workerId,
                                              @Param("elderlyId") Long elderlyId,
                                              @Param("elderlyName") String elderlyName,
                                              @Param("serviceType") Integer serviceType,
                                              @Param("status") Integer status);
}
