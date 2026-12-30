package com.fitclub.module.resource.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitclub.module.resource.entity.Equipment;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface EquipmentMapper extends BaseMapper<Equipment> {
    @Select("SELECT COUNT(*) FROM equipment WHERE venue_id = #{venueId}")
    int countByVenueId(@Param("venueId") Long venueId);
}
