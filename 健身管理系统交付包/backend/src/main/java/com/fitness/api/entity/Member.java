package com.fitness.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 会员 */
@Entity
@Table(name = "member")
@Data
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 32)
    private String memberNo;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(length = 20)
    private String phone;

    @Column(length = 16)
    private String status = "ACTIVE";

    private LocalDateTime createdAt = LocalDateTime.now();
}
