package com.fitclub.security;

import com.fitclub.module.coach.entity.Coach;
import com.fitclub.module.coach.mapper.CoachMapper;
import com.fitclub.module.member.entity.Member;
import com.fitclub.module.member.mapper.MemberMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataScopeAspectTest {
    @Mock MemberMapper memberMapper;
    @Mock CoachMapper coachMapper;
    @InjectMocks DataScopeAspect aspect;

    private DataScope annotation(DataScope.Type type) {
        return new DataScope() {
            @Override public Class<? extends java.lang.annotation.Annotation> annotationType() { return DataScope.class; }
            @Override public Type type() { return type; }
        };
    }

    @AfterEach void clear() { DataScopeContext.clear(); UserContext.clear(); }

    @Test
    void autoAdminGetsGlobalScope() {
        UserContext.set(new LoginUser(1L, "admin", List.of("ADMIN")));
        aspect.before(annotation(DataScope.Type.AUTO));
        DataScopeContext.Scope scope = DataScopeContext.current();
        assertTrue(scope.adminAll());
        assertNull(scope.memberId());
        assertNull(scope.coachId());
        aspect.after(annotation(DataScope.Type.AUTO));
        assertNull(DataScopeContext.current());
    }

    @Test
    void autoCoachGetsCoachId() {
        UserContext.set(new LoginUser(2L, "coach001", List.of("COACH")));
        Coach coach = new Coach();
        coach.setCoachId(7L);
        when(coachMapper.selectByUserId(2L)).thenReturn(coach);
        aspect.before(annotation(DataScope.Type.AUTO));
        assertEquals(7L, DataScopeContext.current().coachId());
        assertFalse(DataScopeContext.current().adminAll());
    }

    @Test
    void autoMemberGetsMemberId() {
        UserContext.set(new LoginUser(10L, "member001", List.of("MEMBER")));
        Member member = new Member();
        member.setMemberId(3L);
        when(memberMapper.selectByUserId(10L)).thenReturn(member);
        aspect.before(annotation(DataScope.Type.AUTO));
        assertEquals(3L, DataScopeContext.current().memberId());
    }

    @Test
    void missingBusinessProfileFallsBackToMinusOne() {
        UserContext.set(new LoginUser(99L, "ghost", List.of("MEMBER")));
        when(memberMapper.selectByUserId(99L)).thenReturn(null);
        aspect.before(annotation(DataScope.Type.AUTO));
        assertEquals(-1L, DataScopeContext.current().memberId());
    }

    @Test
    void noLoginUserDoesNothing() {
        aspect.before(annotation(DataScope.Type.AUTO));
        assertNull(DataScopeContext.current());
    }

    @Test
    void explicitMemberSelfScope() {
        UserContext.set(new LoginUser(10L, "member001", List.of("MEMBER")));
        Member member = new Member();
        member.setMemberId(3L);
        when(memberMapper.selectByUserId(10L)).thenReturn(member);
        aspect.before(annotation(DataScope.Type.MEMBER_SELF));
        assertEquals(3L, DataScopeContext.current().memberId());
        assertNull(DataScopeContext.current().coachId());
    }
}
