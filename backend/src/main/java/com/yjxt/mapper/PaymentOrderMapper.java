package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yjxt.entity.PaymentOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 支付订单 Mapper
 */
@Mapper
public interface PaymentOrderMapper extends BaseMapper<PaymentOrder> {

    /**
     * 分页查询支付订单（含患者姓名、付款人姓名）
     */
    @Select("<script>" +
            "SELECT po.*, ei.name AS elderly_name, su.real_name AS payer_name " +
            "FROM payment_order po " +
            "LEFT JOIN elderly_info ei ON po.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON po.payer_id = su.id " +
            "WHERE po.deleted = 0 " +
            "<if test='elderlyId != null'> AND po.elderly_id = #{elderlyId} </if>" +
            "<if test='payerId != null'> AND po.payer_id = #{payerId} </if>" +
            "<if test='orderType != null'> AND po.order_type = #{orderType} </if>" +
            "<if test='status != null'> AND po.status = #{status} </if>" +
            "ORDER BY po.create_time DESC" +
            "</script>")
    Page<PaymentOrder> selectPageWithDetail(Page<PaymentOrder> page,
                                            @Param("elderlyId") Long elderlyId,
                                            @Param("payerId") Long payerId,
                                            @Param("orderType") Integer orderType,
                                            @Param("status") Integer status);

    /**
     * 根据订单编号查询
     */
    @Select("SELECT po.*, ei.name AS elderly_name, su.real_name AS payer_name " +
            "FROM payment_order po " +
            "LEFT JOIN elderly_info ei ON po.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON po.payer_id = su.id " +
            "WHERE po.order_no = #{orderNo} AND po.deleted = 0")
    PaymentOrder selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 查询患者的订单列表
     */
    @Select("SELECT po.*, ei.name AS elderly_name, su.real_name AS payer_name " +
            "FROM payment_order po " +
            "LEFT JOIN elderly_info ei ON po.elderly_id = ei.id " +
            "LEFT JOIN sys_user su ON po.payer_id = su.id " +
            "WHERE po.elderly_id = #{elderlyId} AND po.deleted = 0 " +
            "ORDER BY po.create_time DESC")
    List<PaymentOrder> selectByElderlyId(@Param("elderlyId") Long elderlyId);
}
