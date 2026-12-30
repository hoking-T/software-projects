package com.fitclub.module.member.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MemberDTO {
    private Long memberId;
    @NotBlank(message = "姓名不能为空")
    private String name;
    @NotBlank(message = "性别不能为空")
    private String gender;
    @NotBlank(message = "手机号不能为空")
    private String phone;
    private LocalDate birthDate;
    private Long coachId;
    private String remark;
    private String status;
}
