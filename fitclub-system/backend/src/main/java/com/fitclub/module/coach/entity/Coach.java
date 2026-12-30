package com.fitclub.module.coach.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("coach")
public class Coach {
    @TableId
    private Long coachId;
    private Long userId;
    private String coachNo;
    private String name;
    private String gender;
    private String phone;
    private String specialty;
    private String bio;
    private LocalDate hireDate;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
