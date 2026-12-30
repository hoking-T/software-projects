package com.fitclub.module.member.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("member")
public class Member {
    @TableId
    private Long memberId;
    private Long userId;
    private String memberNo;
    private String name;
    private String gender;
    private String phone;
    private LocalDate birthDate;
    private Long coachId;
    private LocalDate joinDate;
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
