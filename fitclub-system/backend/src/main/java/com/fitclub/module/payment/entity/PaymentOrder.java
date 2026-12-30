package com.fitclub.module.payment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment_order")
public class PaymentOrder {
    @TableId
    private Long orderId;
    private String orderNo;
    private Long memberId;
    private Long cardTypeId;
    private BigDecimal amount;
    private String payStatus;      // UNPAID/PAYING/PAID/FAILED/CANCELLED
    private String payChannel;
    private String idempotencyKey;
    private LocalDateTime paidTime;
    private Long createBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
