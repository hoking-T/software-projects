package com.fitclub.module.checkin;

import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.booking.entity.Booking;
import com.fitclub.module.booking.mapper.BookingMapper;
import com.fitclub.module.card.service.CardService;
import com.fitclub.module.checkin.dto.CheckinDTO;
import com.fitclub.module.checkin.entity.CheckinRecord;
import com.fitclub.module.checkin.mapper.CheckinMapper;
import com.fitclub.module.checkin.service.impl.CheckinServiceImpl;
import com.fitclub.module.resource.entity.Equipment;
import com.fitclub.module.resource.entity.FitnessItem;
import com.fitclub.module.resource.mapper.EquipmentMapper;
import com.fitclub.module.resource.mapper.FitnessItemMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckinServiceImplTest {
    @Mock CheckinMapper checkinMapper;
    @Mock BookingMapper bookingMapper;
    @Mock EquipmentMapper equipmentMapper;
    @Mock FitnessItemMapper itemMapper;
    @Mock CardService cardService;
    @InjectMocks CheckinServiceImpl service;

    private Booking booking;
    private CheckinDTO dto;

    @BeforeEach
    void setUp() {
        booking = new Booking();
        booking.setBookingId(100L);
        booking.setBookingNo("BK001");
        booking.setMemberId(1L);
        booking.setBookingDate(LocalDate.now());
        LocalTime now = LocalTime.now().withSecond(0).withNano(0);
        booking.setStartTime(now.minusMinutes(10));
        booking.setEndTime(now.plusMinutes(50));
        booking.setStatus("BOOKED");
        booking.setItemId(20L);

        dto = new CheckinDTO();
        dto.setBookingNo("BK001");
    }

    @Test
    void checkinSuccess() {
        when(bookingMapper.selectByBookingNoForUpdate("BK001")).thenReturn(booking);
        FitnessItem item = new FitnessItem();
        item.setCategory("YOGA");
        when(itemMapper.selectById(20L)).thenReturn(item);

        var vo = service.checkin(1L, dto);

        assertEquals("BOOKING", vo.getCheckinType());
        assertEquals(60, vo.getDurationMin());
        assertEquals(240, vo.getCalories()); // 60min * 4 kcal/min
        verify(checkinMapper).insert(any(CheckinRecord.class));
        verify(bookingMapper).complete(100L);
        verify(cardService).deductTimesIfNeeded(1L, null);
    }

    @Test
    void bookingNotOwnedReturns404() {
        when(bookingMapper.selectByBookingNoForUpdate("BK001")).thenReturn(booking);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.checkin(2L, dto));
        assertEquals(ErrorCode.BOOKING_NOT_FOUND, ex.getErrorCode());
    }

    @Test
    void alreadyCompletedReturns409() {
        booking.setStatus("COMPLETED");
        when(bookingMapper.selectByBookingNoForUpdate("BK001")).thenReturn(booking);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.checkin(1L, dto));
        assertEquals(ErrorCode.INVALID_BOOKING_STATUS, ex.getErrorCode());
    }

    @Test
    void outsideWindowReturns409() {
        booking.setBookingDate(LocalDate.now().plusDays(2));
        when(bookingMapper.selectByBookingNoForUpdate("BK001")).thenReturn(booking);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.checkin(1L, dto));
        assertEquals(ErrorCode.CHECKIN_WINDOW_CLOSED, ex.getErrorCode());
    }

    @Test
    void maintenanceEquipmentRejected() {
        dto.setEquipmentId(30L);
        when(bookingMapper.selectByBookingNoForUpdate("BK001")).thenReturn(booking);
        Equipment eq = new Equipment();
        eq.setEquipmentId(30L);
        eq.setStatus(0);
        when(equipmentMapper.selectById(30L)).thenReturn(eq);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.checkin(1L, dto));
        assertEquals(ErrorCode.EQUIPMENT_UNAVAILABLE, ex.getErrorCode());
    }

    @Test
    void equipmentQuantityExhaustedRejected() {
        dto.setEquipmentId(30L);
        when(bookingMapper.selectByBookingNoForUpdate("BK001")).thenReturn(booking);
        Equipment eq = new Equipment();
        eq.setEquipmentId(30L);
        eq.setStatus(1);
        eq.setQuantity(2);
        when(equipmentMapper.selectById(30L)).thenReturn(eq);
        when(checkinMapper.countEquipmentUsing(eq(30L), any(), any(), any())).thenReturn(2);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.checkin(1L, dto));
        assertEquals(ErrorCode.EQUIPMENT_UNAVAILABLE, ex.getErrorCode());
    }
}
