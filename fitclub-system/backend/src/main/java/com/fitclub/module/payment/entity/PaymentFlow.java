package com.fitclub.module.payment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment_flow")
public class PaymentFlow {
    @TableId
    private Long flowId;
    private Long orderId;
    private String tradeNo;
    private BigDecimal amount;
    private String payChannel;
    private String status;
    private LocalDateTime payTime;
    private String remark;
    private LocalDateTime createTime;

    public static PaymentFlow success(PaymentOrder order, String tradeNo, String channel) {
        PaymentFlow f = new PaymentFlow();
        f.setOrderId(order.getOrderId());
        f.setTradeNo(tradeNo);
        f.setAmount(order.getAmount());
        f.setPayChannel(channel);
        f.setStatus("SUCCESS");
        f.setPayTime(LocalDateTime.now());
        return f;
    }
}
