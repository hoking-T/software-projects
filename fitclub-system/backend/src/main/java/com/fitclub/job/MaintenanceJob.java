package com.fitclub.job;

import com.fitclub.module.booking.mapper.BookingMapper;
import com.fitclub.module.card.mapper.MemberCardMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 定时任务：到期卡状态流转 + 已结束未打卡预约置 NO_SHOW */
@Component
@RequiredArgsConstructor
@Slf4j
public class MaintenanceJob {
    private final MemberCardMapper cardMapper;
    private final BookingMapper bookingMapper;

    @Scheduled(cron = "${fitclub.jobs.expire-cron:0 0 1 * * ?}")
    @Transactional(rollbackFor = Exception.class)
    public int expireCards() {
        int rows = cardMapper.expireActiveCards();
        log.info("到期会员卡状态流转: {} 张", rows);
        return rows;
    }

    @Scheduled(cron = "${fitclub.jobs.no-show-cron:0 30 1 * * ?}")
    @Transactional(rollbackFor = Exception.class)
    public int markNoShow() {
        int rows = bookingMapper.markNoShow();
        log.info("未到店预约置 NO_SHOW: {} 条", rows);
        return rows;
    }
}
