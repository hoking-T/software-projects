package com.fitclub.module.card.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("member_card_type")
public class MemberCardType {
    @TableId
    private Long typeId;
    private String typeName;
    private String cardType;      // PERIOD / TIMES
    private Integer durationDays;
    private Integer totalTimes;
    private BigDecimal price;
    private Integer status;
    private String description;

    public boolean isPeriodCard() { return "PERIOD".equals(cardType); }
    public boolean isTimesCard() { return "TIMES".equals(cardType); }
    public java.time.LocalDate calcEndDate(java.time.LocalDate start) {
        return isPeriodCard() ? start.plusDays(durationDays - 1L) : start.plusDays(365);
    }
}
