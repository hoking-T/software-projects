package com.fitclub.module.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitclub.module.payment.entity.PaymentOrder;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

public interface PaymentOrderMapper extends BaseMapper<PaymentOrder> {
    @Select("SELECT * FROM payment_order WHERE order_no = #{orderNo}")
    PaymentOrder selectByOrderNo(@Param("orderNo") String orderNo);

    /** CAS 状态流转：仅当仍为 expected 时更新为 target */
    @Update("UPDATE payment_order SET pay_status = #{target}, pay_channel = #{channel}, update_time = NOW() "
          + "WHERE order_no = #{orderNo} AND pay_status = #{expected}")
    int casUpdateStatus(@Param("orderNo") String orderNo, @Param("expected") String expected,
                        @Param("target") String target, @Param("channel") String channel);

    @Update("UPDATE payment_order SET pay_status = 'PAID', paid_time = #{paidTime}, update_time = NOW() "
          + "WHERE order_no = #{orderNo} AND pay_status = 'PAYING'")
    int markPaid(@Param("orderNo") String orderNo, @Param("paidTime") LocalDateTime paidTime);

    @Update("UPDATE payment_order SET pay_status = 'FAILED', update_time = NOW() "
          + "WHERE order_no = #{orderNo} AND pay_status = 'PAYING'")
    int markFailed(@Param("orderNo") String orderNo);
}
