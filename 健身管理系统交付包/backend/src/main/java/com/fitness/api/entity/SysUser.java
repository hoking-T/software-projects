package com.fitness.api.entity;

import jakarta.persistence.*;
import lombok.Data;

/** 系统用户（登录账号） */
@Entity
@Table(name = "sys_user")
@Data
public class SysUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 60)
    private String username;

    @Column(nullable = false, length = 100)
    private String password;   // BCrypt 哈希

    @Column(length = 60)
    private String realName;

    @Column(length = 20, nullable = false)
    private String role;       // ADMIN / COACH / MEMBER

    @Column(length = 20)
    private String phone;

    @Column(length = 16)
    private String status = "ACTIVE";
}
