package com.fitclub.module.card.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitclub.module.card.entity.MemberCard;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;

public interface MemberCardMapper extends BaseMapper<MemberCard> {
    @Select("SELECT * FROM member_card WHERE order_id = #{orderId}")
    MemberCard selectByOrderId(@Param("orderId") Long orderId);

    /** 有效会员卡：ACTIVE、在有效期内；次卡还需有剩余次数（D04 修复） */
    @Select("SELECT * FROM member_card WHERE member_id = #{memberId} AND status = 'ACTIVE' "
          + "AND #{date} BETWEEN start_date AND end_date AND (remain_times IS NULL OR remain_times > 0) "
          + "ORDER BY end_date DESC LIMIT 1")
    MemberCard selectValidCard(@Param("memberId") Long memberId, @Param("date") LocalDate date);

    @Update("UPDATE member_card SET remain_times = remain_times - 1, "
          + "status = IF(remain_times - 1 = 0, 'EXHAUSTED', status), update_time = NOW() "
          + "WHERE card_id = #{cardId} AND remain_times > 0")
    int deductTimes(@Param("cardId") Long cardId);

    /** 定时任务：ACTIVE 且已过到期日的会员卡置为 EXPIRED */
    @Update("UPDATE member_card SET status = 'EXPIRED', update_time = NOW() "
          + "WHERE status = 'ACTIVE' AND end_date < CURDATE()")
    int expireActiveCards();
}
