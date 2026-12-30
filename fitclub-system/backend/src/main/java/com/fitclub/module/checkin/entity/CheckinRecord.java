package com.fitclub.module.checkin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("checkin_record")
public class CheckinRecord {
    @TableId
    private Long checkinId;
    private Long memberId;
    private Long bookingId;
    private Long equipmentId;
    private String checkinType;   // BOOKING / WALK_IN
    private LocalDateTime checkinTime;
    private Integer durationMin;
    private Integer calories;
    private String remark;
    private LocalDateTime createTime;
}
