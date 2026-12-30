package com.fitclub.module.booking.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("booking")
public class Booking {
    @TableId
    private Long bookingId;
    private String bookingNo;
    private Long memberId;
    private String bookingType;   // ITEM / COACH
    private Long itemId;
    private Long coachId;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;        // BOOKED/COMPLETED/CANCELLED/NO_SHOW
    private String cancelReason;
    private LocalDateTime cancelTime;
    /** 存储生成列，应用层不可写入 */
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private Integer activeFlag;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
