package com.fitclub.module.booking.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitclub.module.booking.entity.Booking;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public interface BookingMapper extends BaseMapper<Booking> {
    @Select("SELECT * FROM booking WHERE booking_no = #{bookingNo} FOR UPDATE")
    Booking selectByBookingNoForUpdate(@Param("bookingNo") String bookingNo);

    /** 会员预约前查看教练已占用时段（仅有效占位） */
    @Select("SELECT start_time, end_time, status, booking_type, booking_no FROM booking "
          + "WHERE coach_id = #{coachId} AND booking_date = #{date} "
          + "AND status IN ('BOOKED','COMPLETED') ORDER BY start_time")
    List<Map<String, Object>> listOccupiedCoachSlots(@Param("coachId") Long coachId, @Param("date") LocalDate date);

    /** 定义在 BookingMapper.xml：半开区间重叠统计 */
    int countCoachOverlap(@Param("coachId") Long coachId, @Param("date") LocalDate date,
                          @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime);

    /** 定义在 BookingMapper.xml：项目同一时段已约人数 */
    int countItemBooked(@Param("itemId") Long itemId, @Param("date") LocalDate date,
                        @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime);

    @Update("UPDATE booking SET status = 'COMPLETED', update_time = NOW() WHERE booking_id = #{bookingId} AND status = 'BOOKED'")
    int complete(@Param("bookingId") Long bookingId);

    /** 开始前不少于 2 小时方可取消；生成列 active_flag 自动变 NULL 释放时段 */
    @Update("UPDATE booking SET status = 'CANCELLED', cancel_reason = #{reason}, cancel_time = NOW(), update_time = NOW() "
          + "WHERE booking_no = #{bookingNo} AND member_id = #{memberId} AND status = 'BOOKED' "
          + "AND TIMESTAMP(booking_date, start_time) >= DATE_ADD(NOW(), INTERVAL 2 HOUR)")
    int cancelIfAllowed(@Param("bookingNo") String bookingNo, @Param("memberId") Long memberId, @Param("reason") String reason);

    /** 定时任务：已结束未打卡的预约置 NO_SHOW，释放统计口径 */
    @Update("UPDATE booking SET status = 'NO_SHOW', update_time = NOW() "
          + "WHERE status = 'BOOKED' AND booking_date < DATE_SUB(CURDATE(), INTERVAL 1 DAY)")
    int markNoShow();
}
