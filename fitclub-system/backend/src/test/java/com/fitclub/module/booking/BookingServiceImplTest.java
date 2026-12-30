package com.fitclub.module.booking;

import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.booking.dto.BookingCreateDTO;
import com.fitclub.module.booking.entity.Booking;
import com.fitclub.module.booking.mapper.BookingMapper;
import com.fitclub.module.booking.service.impl.BookingServiceImpl;
import com.fitclub.module.card.entity.MemberCard;
import com.fitclub.module.card.mapper.MemberCardMapper;
import com.fitclub.module.coach.entity.Coach;
import com.fitclub.module.coach.mapper.CoachMapper;
import com.fitclub.module.member.entity.Member;
import com.fitclub.module.member.mapper.MemberMapper;
import com.fitclub.module.resource.entity.FitnessItem;
import com.fitclub.module.resource.mapper.FitnessItemMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {
    @Mock BookingMapper bookingMapper;
    @Mock MemberMapper memberMapper;
    @Mock MemberCardMapper cardMapper;
    @Mock CoachMapper coachMapper;
    @Mock FitnessItemMapper itemMapper;
    @InjectMocks BookingServiceImpl service;

    private BookingCreateDTO coachDto;
    private BookingCreateDTO itemDto;

    @BeforeEach
    void setUp() {
        coachDto = new BookingCreateDTO();
        coachDto.setBookingType("COACH");
        coachDto.setCoachId(10L);
        coachDto.setBookingDate(LocalDate.now().plusDays(3));
        coachDto.setStartTime(LocalTime.of(10, 0));
        coachDto.setEndTime(LocalTime.of(11, 0));

        itemDto = new BookingCreateDTO();
        itemDto.setBookingType("ITEM");
        itemDto.setItemId(20L);
        itemDto.setBookingDate(LocalDate.now().plusDays(3));
        itemDto.setStartTime(LocalTime.of(10, 0));
        itemDto.setEndTime(LocalTime.of(11, 0));

        Member member = new Member();
        member.setStatus("ACTIVE");
        lenient().when(memberMapper.selectById(1L)).thenReturn(member);
        MemberCard card = new MemberCard();
        lenient().when(cardMapper.selectValidCard(eq(1L), any())).thenReturn(card);
    }

    @Test
    void coachBookingSuccess() {
        Coach coach = new Coach();
        coach.setStatus("ACTIVE");
        when(coachMapper.selectForUpdate(10L)).thenReturn(coach);
        when(bookingMapper.countCoachOverlap(anyLong(), any(), any(), any())).thenReturn(0);
        when(bookingMapper.insert(any(Booking.class))).thenReturn(1);

        Booking result = service.createBooking(1L, coachDto);
        assertEquals("BOOKED", result.getStatus());
        assertEquals(10L, result.getCoachId());
        assertNull(result.getItemId());
        verify(coachMapper).selectForUpdate(10L);
    }

    @Test
    void coachConflictReturns409() {
        Coach coach = new Coach();
        coach.setStatus("ACTIVE");
        when(coachMapper.selectForUpdate(10L)).thenReturn(coach);
        when(bookingMapper.countCoachOverlap(anyLong(), any(), any(), any())).thenReturn(1);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.createBooking(1L, coachDto));
        assertEquals(ErrorCode.BOOKING_CONFLICT, ex.getErrorCode());
        verify(bookingMapper, never()).insert(any(Booking.class));
    }

    @Test
    void uniqueIndexFallbackConvertsDuplicateKeyToConflict() {
        Coach coach = new Coach();
        coach.setStatus("ACTIVE");
        when(coachMapper.selectForUpdate(10L)).thenReturn(coach);
        when(bookingMapper.countCoachOverlap(anyLong(), any(), any(), any())).thenReturn(0);
        when(bookingMapper.insert(any(Booking.class))).thenThrow(new DuplicateKeyException("uk_coach_slot"));

        BusinessException ex = assertThrows(BusinessException.class, () -> service.createBooking(1L, coachDto));
        assertEquals(ErrorCode.BOOKING_CONFLICT, ex.getErrorCode());
    }

    @Test
    void itemCapacityFullReturns409() {
        FitnessItem item = new FitnessItem();
        item.setStatus(1);
        item.setCapacity(5);
        when(itemMapper.selectForUpdate(20L)).thenReturn(item);
        when(bookingMapper.countItemBooked(anyLong(), any(), any(), any())).thenReturn(5);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.createBooking(1L, itemDto));
        assertEquals(ErrorCode.BOOKING_FULL, ex.getErrorCode());
    }

    @Test
    void itemBookingSuccess() {
        FitnessItem item = new FitnessItem();
        item.setStatus(1);
        item.setCapacity(5);
        when(itemMapper.selectForUpdate(20L)).thenReturn(item);
        when(bookingMapper.countItemBooked(anyLong(), any(), any(), any())).thenReturn(4);
        when(bookingMapper.insert(any(Booking.class))).thenReturn(1);

        Booking b = service.createBooking(1L, itemDto);
        assertEquals(20L, b.getItemId());
        assertNull(b.getCoachId());
    }

    @Test
    void disabledMemberRejected() {
        when(memberMapper.selectById(1L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.createBooking(1L, coachDto));
        assertEquals(ErrorCode.MEMBER_DISABLED, ex.getErrorCode());
    }

    @Test
    void invalidCardRejected() {
        when(cardMapper.selectValidCard(eq(1L), any())).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.createBooking(1L, coachDto));
        assertEquals(ErrorCode.CARD_INVALID, ex.getErrorCode());
    }

    @Test
    void cancelReliesOnConditionalUpdate() {
        when(bookingMapper.cancelIfAllowed("BK001", 1L, "临时有事")).thenReturn(0);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.cancel("BK001", 1L, "临时有事"));
        assertEquals(ErrorCode.CANCEL_NOT_ALLOWED, ex.getErrorCode());
    }
}
