package com.fitclub.module.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class BookingCreateDTO {
    @NotBlank(message = "预约类型不能为空")
    private String bookingType;   // ITEM / COACH
    private Long itemId;
    private Long coachId;
    @NotNull(message = "预约日期不能为空")
    private LocalDate bookingDate;
    @NotNull(message = "开始时间不能为空")
    private LocalTime startTime;
    @NotNull(message = "结束时间不能为空")
    private LocalTime endTime;
    private String remark;
}
