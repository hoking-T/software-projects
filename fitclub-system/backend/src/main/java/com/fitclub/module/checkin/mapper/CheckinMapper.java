package com.fitclub.module.checkin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitclub.module.checkin.entity.CheckinRecord;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public interface CheckinMapper extends BaseMapper<CheckinRecord> {

    /** 并发/重叠时段内的器械占用统计，定义在 CheckinMapper.xml */
    int countEquipmentUsing(@Param("equipmentId") Long equipmentId,
                            @Param("date") LocalDate date,
                            @Param("startTime") LocalTime startTime,
                            @Param("endTime") LocalTime endTime);

    /** 统计会员在日期范围内的累计训练时长与次数 */
    Long sumDurationMin(@Param("memberId") Long memberId,
                        @Param("from") LocalDateTime from,
                        @Param("to") LocalDateTime to);
}
