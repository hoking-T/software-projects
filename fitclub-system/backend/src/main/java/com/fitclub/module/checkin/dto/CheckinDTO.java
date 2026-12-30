package com.fitclub.module.checkin.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 预约核销打卡入参（对应 F20） */
@Data
public class CheckinDTO {
    @NotNull(message = "预约号不能为空")
    private String bookingNo;
    /** 可选：本次训练使用的器械编号 */
    private Long equipmentId;
    /** 可选备注 */
    private String remark;
}
