package com.fitclub.module.checkin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.module.checkin.dto.CheckinDTO;
import com.fitclub.module.checkin.entity.CheckinRecord;
import com.fitclub.module.checkin.vo.CheckinVO;

import java.time.LocalDate;
import java.util.Map;

public interface CheckinService {
    /** 预约核销打卡：归属/状态/窗口/器械校验 + 写记录 + 完成预约 + 次卡扣减 */
    CheckinVO checkin(Long memberId, CheckinDTO dto);

    /** 会员本人训练记录分页（F21） */
    IPage<CheckinRecord> pageMine(Long memberId, LocalDate from, LocalDate to, long page, long size);

    /** 会员训练汇总：累计次数、时长、消耗（F21） */
    Map<String, Object> summary(Long memberId, LocalDate from, LocalDate to);

    /** 教练按学员查看历史训练记录（F23），由调用方保证数据权限归属 */
    IPage<CheckinRecord> pageByMemberForCoach(Long memberId, LocalDate from, LocalDate to, long page, long size);
}
