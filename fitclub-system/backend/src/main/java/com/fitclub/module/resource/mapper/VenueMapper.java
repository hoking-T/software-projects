package com.fitclub.module.resource.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitclub.module.resource.entity.Venue;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface VenueMapper extends BaseMapper<Venue> {
    @Select("SELECT COUNT(*) FROM fitness_item WHERE venue_id = #{venueId}")
    int countByVenueId(@Param("venueId") Long venueId);
}
