package com.fitclub.module.coach.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.module.coach.dto.CoachDTO;
import com.fitclub.module.coach.entity.Coach;

public interface CoachService {
    Coach create(CoachDTO dto);
    Coach update(CoachDTO dto);
    void disable(Long coachId);
    IPage<Coach> page(long page, long size, String keyword);
}
