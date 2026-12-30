package com.fitclub.module.coach.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CoachDTO {
    private Long coachId;
    @NotBlank(message = "姓名不能为空")
    private String name;
    @NotBlank(message = "性别不能为空")
    private String gender;
    @NotBlank(message = "手机号不能为空")
    private String phone;
    private String specialty;
    private String bio;
    private LocalDate hireDate;
    private String status;
}
