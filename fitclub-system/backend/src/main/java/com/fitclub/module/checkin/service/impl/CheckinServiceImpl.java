package com.fitclub.module.checkin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.booking.entity.Booking;
import com.fitclub.module.booking.mapper.BookingMapper;
import com.fitclub.module.card.service.CardService;
import com.fitclub.module.checkin.dto.CheckinDTO;
import com.fitclub.module.checkin.entity.CheckinRecord;
import com.fitclub.module.checkin.mapper.CheckinMapper;
import com.fitclub.module.checkin.service.CheckinService;
import com.fitclub.module.checkin.vo.CheckinVO;
import com.fitclub.module.resource.entity.Equipment;
import com.fitclub.module.resource.entity.FitnessItem;
import com.fitclub.module.resource.mapper.EquipmentMapper;
import com.fitclub.module.resource.mapper.FitnessItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** 对应《系统实现及部署报告》代码 4-10：打卡窗口、器械占用、预约核销与次卡扣减 */
@Service
@RequiredArgsConstructor
public class CheckinServiceImpl implements CheckinService {
    private final CheckinMapper checkinMapper;
    private final BookingMapper bookingMapper;
    private final EquipmentMapper equipmentMapper;
    private final FitnessItemMapper itemMapper;
    private final CardService cardService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinVO checkin(Long memberId, CheckinDTO dto) {
        Booking booking = bookingMapper.selectByBookingNoForUpdate(dto.getBookingNo());
        if (booking == null || !memberId.equals(booking.getMemberId())) {
            throw new BusinessException(ErrorCode.BOOKING_NOT_FOUND);
        }
        if (!"BOOKED".equals(booking.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_BOOKING_STATUS);
        }

        LocalDateTime start = LocalDateTime.of(booking.getBookingDate(), booking.getStartTime());
        LocalDateTime end = LocalDateTime.of(booking.getBookingDate(), booking.getEndTime());
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(start.minusMinutes(30)) || now.isAfter(end.plusMinutes(30))) {
            throw new BusinessException(ErrorCode.CHECKIN_WINDOW_CLOSED);
        }

        if (dto.getEquipmentId() != null) {
            Equipment eq = equipmentMapper.selectById(dto.getEquipmentId());
            if (eq == null || !Integer.valueOf(1).equals(eq.getStatus())) {
                throw new BusinessException(ErrorCode.EQUIPMENT_UNAVAILABLE);
            }
            int using = checkinMapper.countEquipmentUsing(eq.getEquipmentId(),
                    booking.getBookingDate(), booking.getStartTime(), booking.getEndTime());
            if (using >= eq.getQuantity()) {
                throw new BusinessException(ErrorCode.EQUIPMENT_UNAVAILABLE);
            }
        }

        int duration = (int) Duration.between(start, end).toMinutes();
        int calories = estimateCalories(booking.getItemId(), duration);

        CheckinRecord record = new CheckinRecord();
        record.setMemberId(memberId);
        record.setBookingId(booking.getBookingId());
        record.setEquipmentId(dto.getEquipmentId());
        record.setCheckinType("BOOKING");
        record.setCheckinTime(now);
        record.setDurationMin(duration);
        record.setCalories(calories);
        record.setRemark(dto.getRemark());
        checkinMapper.insert(record);                          // 1) 写打卡记录
        bookingMapper.complete(booking.getBookingId());        // 2) 核销预约
        cardService.deductTimesIfNeeded(memberId, null);       // 3) 次卡扣减 1 次
        return CheckinVO.from(record, booking.getBookingNo());
    }

    @Override
    public IPage<CheckinRecord> pageMine(Long memberId, LocalDate from, LocalDate to, long page, long size) {
        return pageByMember(memberId, from, to, page, size);
    }

    @Override
    public Map<String, Object> summary(Long memberId, LocalDate from, LocalDate to) {
        LocalDateTime fromTime = from == null ? LocalDate.now().minusMonths(1).atStartOfDay() : from.atStartOfDay();
        LocalDateTime toTime = to == null ? LocalDate.now().plusDays(1).atStartOfDay() : to.plusDays(1).atStartOfDay();
        Long count = checkinMapper.selectCount(Wrappers.<CheckinRecord>lambdaQuery()
                .eq(CheckinRecord::getMemberId, memberId)
                .ge(CheckinRecord::getCheckinTime, fromTime)
                .lt(CheckinRecord::getCheckinTime, toTime));
        Long totalMin = checkinMapper.sumDurationMin(memberId, fromTime, toTime);
        Long totalCalories = checkinMapper.selectMaps(Wrappers.<CheckinRecord>lambdaQuery()
                .select(CheckinRecord::getCalories)
                .eq(CheckinRecord::getMemberId, memberId)
                .ge(CheckinRecord::getCheckinTime, fromTime)
                .lt(CheckinRecord::getCheckinTime, toTime))
                .stream().mapToLong(m -> ((Number) m.getOrDefault("calories", 0)).longValue()).sum();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("count", count);
        result.put("totalMinutes", totalMin);
        result.put("totalCalories", totalCalories);
        return result;
    }

    @Override
    public IPage<CheckinRecord> pageByMemberForCoach(Long memberId, LocalDate from, LocalDate to, long page, long size) {
        return pageByMember(memberId, from, to, page, size);
    }

    private IPage<CheckinRecord> pageByMember(Long memberId, LocalDate from, LocalDate to, long page, long size) {
        var q = Wrappers.<CheckinRecord>lambdaQuery().eq(CheckinRecord::getMemberId, memberId);
        if (from != null) q.ge(CheckinRecord::getCheckinTime, from.atStartOfDay());
        if (to != null) q.lt(CheckinRecord::getCheckinTime, to.plusDays(1).atStartOfDay());
        return checkinMapper.selectPage(new Page<>(page, size), q.orderByDesc(CheckinRecord::getCheckinTime));
    }

    /** 消耗估算：项目分类强度系数 × 时长，四舍五入（见报告 2.6.2） */
    private int estimateCalories(Long itemId, int durationMin) {
        double factor = 6.0;
        if (itemId != null) {
            FitnessItem item = itemMapper.selectById(itemId);
            if (item != null && item.getCategory() != null) {
                factor = switch (item.getCategory()) {
                    case "STRENGTH", "BOXING" -> 7.0;
                    case "YOGA", "PILATES" -> 4.0;
                    case "SPINNING" -> 8.0;
                    default -> 6.0;
                };
            }
        }
        return (int) Math.round(durationMin * factor);
    }
}
