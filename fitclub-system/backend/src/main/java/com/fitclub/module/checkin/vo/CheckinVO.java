package com.fitclub.module.checkin.vo;

import com.fitclub.module.checkin.entity.CheckinRecord;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/** 打卡结果回执（对应 F20 输出） */
@Data
@Builder
public class CheckinVO {
    private Long checkinId;
    private String bookingNo;
    private String checkinType;
    private LocalDateTime checkinTime;
    private Integer durationMin;
    private Integer calories;
    private String remark;

    public static CheckinVO from(CheckinRecord r, String bookingNo) {
        return CheckinVO.builder()
                .checkinId(r.getCheckinId())
                .bookingNo(bookingNo)
                .checkinType(r.getCheckinType())
                .checkinTime(r.getCheckinTime())
                .durationMin(r.getDurationMin())
                .calories(r.getCalories())
                .remark(r.getRemark())
                .build();
    }
}
