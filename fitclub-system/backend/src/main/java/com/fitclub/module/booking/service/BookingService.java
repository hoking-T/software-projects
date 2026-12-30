package com.fitclub.module.booking.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.module.booking.dto.BookingCreateDTO;
import com.fitclub.module.booking.entity.Booking;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface BookingService {
    Booking createBooking(Long memberId, BookingCreateDTO dto);
    void cancel(String bookingNo, Long memberId, String reason);
    IPage<Booking> pageByMember(Long memberId, String status, long page, long size);
    IPage<Booking> pageByCoach(Long coachId, LocalDate date, long page, long size);
    List<Map<String, Object>> occupiedCoachSlots(Long coachId, LocalDate date);
}
