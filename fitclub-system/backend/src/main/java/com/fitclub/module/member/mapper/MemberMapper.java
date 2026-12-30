package com.fitclub.module.member.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.module.member.entity.Member;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface MemberMapper extends BaseMapper<Member> {
    @Select("SELECT * FROM member WHERE user_id = #{userId}")
    Member selectByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM member WHERE phone = #{phone} AND (#{excludeId} IS NULL OR member_id <> #{excludeId})")
    int countByPhone(@Param("phone") String phone, @Param("excludeId") Long excludeId);

    @Select("SELECT COUNT(*) FROM member WHERE coach_id = #{coachId} AND status = 'ACTIVE'")
    int countActiveByCoach(@Param("coachId") Long coachId);

    IPage<Member> selectPageWithKeyword(IPage<Member> page, @Param("keyword") String keyword,
                                        @Param("status") String status, @Param("coachId") Long coachId);
}
