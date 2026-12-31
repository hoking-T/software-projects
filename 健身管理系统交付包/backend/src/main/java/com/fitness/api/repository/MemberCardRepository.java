package com.fitness.api.repository;

import com.fitness.api.entity.MemberCard;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberCardRepository extends JpaRepository<MemberCard, Long> {
}
