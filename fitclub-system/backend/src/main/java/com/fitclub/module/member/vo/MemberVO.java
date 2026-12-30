package com.fitclub.module.member.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class MemberVO {
    private Long memberId;
    private String memberNo;
    private String name;
    private String gender;
    private String phone;      // 已脱敏
    private Long coachId;
    private String coachName;
    private LocalDate joinDate;
    private String status;

    /** 手机号脱敏：前 3 位 + **** + 后 4 位 */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
