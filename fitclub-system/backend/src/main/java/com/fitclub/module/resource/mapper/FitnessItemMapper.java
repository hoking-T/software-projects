package com.fitclub.module.resource.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitclub.module.resource.entity.FitnessItem;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface FitnessItemMapper extends BaseMapper<FitnessItem> {
    @Select("SELECT * FROM fitness_item WHERE item_id = #{itemId} FOR UPDATE")
    FitnessItem selectForUpdate(@Param("itemId") Long itemId);

    @Select("SELECT COUNT(*) FROM fitness_item WHERE venue_id = #{venueId}")
    int countByVenueId(@Param("venueId") Long venueId);
}
