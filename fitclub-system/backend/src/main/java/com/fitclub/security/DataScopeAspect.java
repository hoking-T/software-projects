package com.fitclub.security;

import com.fitclub.module.coach.mapper.CoachMapper;
import com.fitclub.module.member.mapper.MemberMapper;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

/** 数据权限切面：把角色归属范围写入 DataScopeContext，供 Service/Mapper 追加归属条件 */
@Aspect
@Component
@RequiredArgsConstructor
public class DataScopeAspect {
    private final MemberMapper memberMapper;
    private final CoachMapper coachMapper;

    @Before("@annotation(dataScope) || @within(dataScope)")
    public void before(DataScope dataScope) {
        LoginUser user = UserContext.get();
        if (user == null) {
            return;
        }
        DataScope.Type type = dataScope.type();
        if (type == DataScope.Type.AUTO) {
            type = user.hasRole("ADMIN") ? DataScope.Type.ADMIN_ALL
                 : user.hasRole("COACH") ? DataScope.Type.COACH_STUDENT
                 : DataScope.Type.MEMBER_SELF;
        }
        Long memberId = null;
        Long coachId = null;
        boolean adminAll = type == DataScope.Type.ADMIN_ALL;
        if (type == DataScope.Type.MEMBER_SELF) {
            var member = memberMapper.selectByUserId(user.userId());
            memberId = member == null ? -1L : member.getMemberId();
        } else if (type == DataScope.Type.COACH_STUDENT) {
            var coach = coachMapper.selectByUserId(user.userId());
            coachId = coach == null ? -1L : coach.getCoachId();
        }
        DataScopeContext.set(new DataScopeContext.Scope(user.userId(), memberId, coachId, adminAll));
    }

    @After("@annotation(dataScope) || @within(dataScope)")
    public void after(DataScope dataScope) {
        DataScopeContext.clear();
    }
}
