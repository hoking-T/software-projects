package com.fitness.api.entity;

import jakarta.persistence.*;
import lombok.Data;

/** 教练 */
@Entity
@Table(name = "coach")
@Data
public class Coach {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 32)
    private String coachNo;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(length = 255)
    private String specialties;

    @Column(length = 16)
    private String status = "ACTIVE";
}
