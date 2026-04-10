package com.yjxt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yjxt.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 支付流水 Mapper
 */
@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {

    /**
     * 根据支付订单ID查询流水列表
     */
    @Select("SELECT * FROM payment_record WHERE payment_order_id = #{paymentOrderId} AND deleted = 0 ORDER BY create_time DESC")
    List<PaymentRecord> selectByOrderId(@Param("paymentOrderId") Long paymentOrderId);

    /**
     * 根据订单编号查询流水
     */
    @Select("SELECT * FROM payment_record WHERE order_no = #{orderNo} AND deleted = 0 ORDER BY create_time DESC")
    List<PaymentRecord> selectByOrderNo(@Param("orderNo") String orderNo);
}
