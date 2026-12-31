package com.fitness.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 预约 */
@Entity
@Table(name = "booking")
@Data
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 60)
    private String memberName;

    @Column(length = 60)
    private String coachName;

    @Column(nullable = false, length = 100)
    private String itemName;

    private LocalDateTime startAt;

    private LocalDateTime endAt;

    @Column(length = 20)
    private String status = "BOOKED";

    private LocalDateTime createdAt = LocalDateTime.now();
}
