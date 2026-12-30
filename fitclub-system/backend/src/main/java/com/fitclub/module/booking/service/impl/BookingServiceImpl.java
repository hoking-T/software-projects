package com.fitclub.module.booking.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.booking.dto.BookingCreateDTO;
import com.fitclub.module.booking.entity.Booking;
import com.fitclub.module.booking.mapper.BookingMapper;
import com.fitclub.module.booking.service.BookingService;
import com.fitclub.module.card.entity.MemberCard;
import com.fitclub.module.card.mapper.MemberCardMapper;
import com.fitclub.module.coach.entity.Coach;
import com.fitclub.module.coach.mapper.CoachMapper;
import com.fitclub.module.member.entity.Member;
import com.fitclub.module.member.mapper.MemberMapper;
import com.fitclub.module.resource.entity.FitnessItem;
import com.fitclub.module.resource.mapper.FitnessItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** 对应《系统实现及部署报告》代码 4-7：行锁 + 半开区间重叠/容量校验 + 唯一索引兜底 */
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingMapper bookingMapper;
    private final MemberMapper memberMapper;
    private final MemberCardMapper cardMapper;
    private final CoachMapper coachMapper;
    private final FitnessItemMapper itemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Booking createBooking(Long memberId, BookingCreateDTO dto) {
        Member member = memberMapper.selectById(memberId);
        if (member == null || !"ACTIVE".equals(member.getStatus())) {
            throw new BusinessException(ErrorCode.MEMBER_DISABLED);
        }
        MemberCard card = cardMapper.selectValidCard(memberId, dto.getBookingDate());
        if (card == null) throw new BusinessException(ErrorCode.CARD_INVALID);

        if ("COACH".equals(dto.getBookingType())) {
            Coach coach = coachMapper.selectForUpdate(dto.getCoachId()); // 行锁串行化
            if (coach == null || !"ACTIVE".equals(coach.getStatus())) {
                throw new BusinessException(ErrorCode.COACH_NOT_FOUND);
            }
            int overlap = bookingMapper.countCoachOverlap(dto.getCoachId(), dto.getBookingDate(),
                    dto.getStartTime(), dto.getEndTime());
            if (overlap > 0) throw new BusinessException(ErrorCode.BOOKING_CONFLICT);
        } else if ("ITEM".equals(dto.getBookingType())) {
            FitnessItem item = itemMapper.selectForUpdate(dto.getItemId()); // 行锁串行化
            if (item == null || !Integer.valueOf(1).equals(item.getStatus())) {
                throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
            }
            int booked = bookingMapper.countItemBooked(dto.getItemId(), dto.getBookingDate(),
                    dto.getStartTime(), dto.getEndTime());
            if (booked >= item.getCapacity()) throw new BusinessException(ErrorCode.BOOKING_FULL);
        } else {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "预约类型必须为 ITEM 或 COACH");
        }

        Booking booking = new Booking();
        booking.setBookingNo(nextBookingNo());
        booking.setMemberId(memberId);
        booking.setBookingType(dto.getBookingType());
        booking.setItemId("ITEM".equals(dto.getBookingType()) ? dto.getItemId() : null);
        booking.setCoachId("COACH".equals(dto.getBookingType()) ? dto.getCoachId() : null);
        booking.setBookingDate(dto.getBookingDate());
        booking.setStartTime(dto.getStartTime());
        booking.setEndTime(dto.getEndTime());
        booking.setStatus("BOOKED");
        try {
            bookingMapper.insert(booking);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.BOOKING_CONFLICT); // uk_coach_slot 并发兜底
        }
        return booking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(String bookingNo, Long memberId, String reason) {
        int rows = bookingMapper.cancelIfAllowed(bookingNo, memberId, reason);
        if (rows == 0) throw new BusinessException(ErrorCode.CANCEL_NOT_ALLOWED);
    }

    @Override
    public IPage<Booking> pageByMember(Long memberId, String status, long page, long size) {
        var q = Wrappers.<Booking>lambdaQuery().eq(Booking::getMemberId, memberId);
        if (status != null && !status.isBlank()) q.eq(Booking::getStatus, status);
        return bookingMapper.selectPage(new Page<>(page, size), q.orderByDesc(Booking::getBookingDate, Booking::getStartTime));
    }

    @Override
    public IPage<Booking> pageByCoach(Long coachId, LocalDate date, long page, long size) {
        var q = Wrappers.<Booking>lambdaQuery().eq(Booking::getCoachId, coachId);
        if (date != null) q.eq(Booking::getBookingDate, date);
        return bookingMapper.selectPage(new Page<>(page, size), q.orderByDesc(Booking::getBookingDate, Booking::getStartTime));
    }

    @Override
    public List<Map<String, Object>> occupiedCoachSlots(Long coachId, LocalDate date) {
        return bookingMapper.listOccupiedCoachSlots(coachId, date);
    }

    private String nextBookingNo() {
        return "BK" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + String.format("%04d", (int) (Math.random() * 10000));
    }
}
