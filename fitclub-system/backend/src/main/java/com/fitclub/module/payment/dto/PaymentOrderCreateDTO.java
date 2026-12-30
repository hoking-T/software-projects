package com.fitclub.module.payment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentOrderCreateDTO {
    @NotNull(message = "会员编号不能为空")
    private Long memberId;
    @NotNull(message = "卡类型编号不能为空")
    private Long cardTypeId;
    private String idempotencyKey;
}
