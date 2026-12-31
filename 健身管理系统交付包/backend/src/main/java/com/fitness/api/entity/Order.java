package com.fitness.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 缴费订单 */
@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 40)
    private String orderNo;

    @Column(length = 60)
    private String memberName;

    @Column(length = 60)
    private String cardName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(length = 20)
    private String payMethod;

    @Column(length = 20)
    private String status = "PAID";

    private LocalDateTime createdAt = LocalDateTime.now();
}
