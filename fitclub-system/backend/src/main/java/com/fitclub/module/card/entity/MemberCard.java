package com.fitclub.module.card.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("member_card")
public class MemberCard {
    @TableId
    private Long cardId;
    private String cardNo;
    private Long memberId;
    private Long typeId;
    private Long orderId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer remainTimes;
    private String status;      // ACTIVE/FROZEN/EXPIRED/EXHAUSTED

    public boolean isValidOn(LocalDate date) {
        return "ACTIVE".equals(status) && !date.isBefore(startDate) && !date.isAfter(endDate)
                && (remainTimes == null || remainTimes > 0);
    }
}
