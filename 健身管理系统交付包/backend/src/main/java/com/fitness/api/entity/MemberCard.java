package com.fitness.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

/** 会员持有的会员卡 */
@Entity
@Table(name = "member_card")
@Data
public class MemberCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32)
    private String memberNo;

    @Column(length = 60)
    private String cardTypeName;

    @Column(length = 16)
    private String cardKind;

    @Column(unique = true, nullable = false, length = 40)
    private String cardNo;

    @Column(length = 16)
    private String status = "ACTIVE";

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer totalCount;

    private Integer remainingCount;
}
