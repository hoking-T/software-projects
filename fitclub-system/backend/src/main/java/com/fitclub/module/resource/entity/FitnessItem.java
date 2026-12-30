package com.fitclub.module.resource.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("fitness_item")
public class FitnessItem {
    @TableId
    private Long itemId;
    private String itemName;
    private String category;
    private String difficulty;
    private Integer durationMin;
    private Integer capacity;
    private Long venueId;
    private BigDecimal price;
    private String description;
    private Integer status;
}
