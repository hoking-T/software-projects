package com.fitclub.module.coach.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitclub.module.coach.entity.Coach;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface CoachMapper extends BaseMapper<Coach> {
    @Select("SELECT * FROM coach WHERE user_id = #{userId}")
    Coach selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM coach WHERE coach_id = #{coachId} FOR UPDATE")
    Coach selectForUpdate(@Param("coachId") Long coachId);
}
