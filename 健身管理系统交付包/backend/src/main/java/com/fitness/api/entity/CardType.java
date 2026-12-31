package com.fitness.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

/** 会员卡种 */
@Entity
@Table(name = "card_type")
@Data
public class CardType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(nullable = false, length = 16)
    private String cardKind;   // PERIOD 周期卡 / COUNT 次卡

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    private Integer validDays;

    private Integer totalCount;

    @Column(length = 16)
    private String status = "ACTIVE";
}
