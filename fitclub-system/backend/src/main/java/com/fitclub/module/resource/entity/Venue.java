package com.fitclub.module.resource.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("venue")
public class Venue {
    @TableId
    private Long venueId;
    private String venueName;
    private String venueType;
    private String location;
    private Integer capacity;
    private Integer status;
}
