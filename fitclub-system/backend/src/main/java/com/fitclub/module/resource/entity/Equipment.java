package com.fitclub.module.resource.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("equipment")
public class Equipment {
    @TableId
    private Long equipmentId;
    private String equipmentName;
    private String model;
    private Long venueId;
    private Integer quantity;
    private Integer status;
    private LocalDate purchaseDate;
    private String remark;
}
