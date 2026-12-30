package com.fitclub.module.member;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.auth.entity.SysUser;
import com.fitclub.module.auth.mapper.SysRoleMapper;
import com.fitclub.module.auth.mapper.SysUserMapper;
import com.fitclub.module.coach.entity.Coach;
import com.fitclub.module.coach.mapper.CoachMapper;
import com.fitclub.module.member.dto.MemberDTO;
import com.fitclub.module.member.entity.Member;
import com.fitclub.module.member.mapper.MemberMapper;
import com.fitclub.module.member.service.impl.MemberServiceImpl;
import com.fitclub.module.member.vo.MemberVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceImplTest {
    @Mock MemberMapper memberMapper;
    @Mock SysUserMapper userMapper;
    @Mock SysRoleMapper roleMapper;
    @Mock CoachMapper coachMapper;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks MemberServiceImpl service;

    private MemberDTO dto;

    @BeforeEach
    void setUp() {
        dto = new MemberDTO();
        dto.setName("测试会员");
        dto.setGender("M");
        dto.setPhone("13811112222");
        dto.setBirthDate(LocalDate.of(1998, 1, 1));
        dto.setCoachId(1L);
    }

    @Test
    void createSuccess() {
        when(memberMapper.countByPhone("13811112222", null)).thenReturn(0);
        when(userMapper.existsByUsername("13811112222")).thenReturn(0);
        when(passwordEncoder.encode("112222")).thenReturn("$2b$hash");
        when(roleMapper.selectIdByCode("MEMBER")).thenReturn(2L);
        when(coachMapper.selectById(1L)).thenReturn(coach("王强"));

        var vo = service.create(dto);
        assertEquals("测试会员", vo.getName());
        assertEquals("138****2222", vo.getPhone());
        assertEquals("王强", vo.getCoachName());
        verify(userMapper).insert(any(SysUser.class));
        verify(roleMapper).insertUserRole(any(), eq(2L));
        verify(memberMapper).insert(any(Member.class));
    }

    @Test
    void createDuplicatePhoneRejected() {
        when(memberMapper.countByPhone("13811112222", null)).thenReturn(1);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.create(dto));
        assertEquals(ErrorCode.PHONE_EXISTS, ex.getErrorCode());
        verify(userMapper, never()).insert(any(SysUser.class));
    }

    @Test
    void createDuplicateUsernameRejected() {
        when(memberMapper.countByPhone("13811112222", null)).thenReturn(0);
        when(userMapper.existsByUsername("13811112222")).thenReturn(1);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.create(dto));
        assertEquals(ErrorCode.USERNAME_EXISTS, ex.getErrorCode());
    }

    @Test
    void createShortPhoneUsesWholePhoneAsPassword() {
        dto.setPhone("12345");
        when(memberMapper.countByPhone("12345", null)).thenReturn(0);
        when(userMapper.existsByUsername("12345")).thenReturn(0);
        when(passwordEncoder.encode("12345")).thenReturn("$2b$hash");
        when(roleMapper.selectIdByCode("MEMBER")).thenReturn(2L);
        service.create(dto);
        verify(passwordEncoder).encode("12345");
    }

    @Test
    void updateSuccess() {
        Member m = new Member();
        m.setMemberId(5L);
        m.setUserId(10L);
        m.setPhone("13800000001");
        when(memberMapper.selectById(5L)).thenReturn(m);
        when(memberMapper.countByPhone("13811112222", 5L)).thenReturn(0);
        when(coachMapper.selectById(1L)).thenReturn(coach("王强"));

        dto.setMemberId(5L);
        var vo = service.update(dto);
        assertEquals("测试会员", vo.getName());
        assertEquals("138****2222", vo.getPhone());
        verify(memberMapper).updateById(m);
    }

    @Test
    void updateMissingMemberRejected() {
        dto.setMemberId(99L);
        when(memberMapper.selectById(99L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.update(dto));
        assertEquals(ErrorCode.MEMBER_DISABLED, ex.getErrorCode());
    }

    @Test
    void updateDuplicatePhoneRejected() {
        Member m = new Member();
        m.setMemberId(5L);
        when(memberMapper.selectById(5L)).thenReturn(m);
        when(memberMapper.countByPhone("13811112222", 5L)).thenReturn(1);
        dto.setMemberId(5L);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.update(dto));
        assertEquals(ErrorCode.PHONE_EXISTS, ex.getErrorCode());
    }

    @Test
    void disableAlsoDisablesLoginAccount() {
        Member m = new Member();
        m.setMemberId(5L);
        m.setUserId(10L);
        SysUser user = new SysUser();
        user.setUserId(10L);
        user.setStatus(1);
        when(memberMapper.selectById(5L)).thenReturn(m);
        when(userMapper.selectById(10L)).thenReturn(user);

        service.disable(5L);
        assertEquals("DISABLED", m.getStatus());
        assertEquals(0, user.getStatus());
        verify(memberMapper).updateById(m);
        verify(userMapper).updateById(user);
    }

    @Test
    void disableWithMissingAccountStillDisablesMember() {
        Member m = new Member();
        m.setMemberId(5L);
        m.setUserId(10L);
        when(memberMapper.selectById(5L)).thenReturn(m);
        when(userMapper.selectById(10L)).thenReturn(null);
        service.disable(5L);
        verify(memberMapper).updateById(m);
        verify(userMapper, never()).updateById(any(SysUser.class));
    }

    @Test
    void disableMissingMemberRejected() {
        when(memberMapper.selectById(99L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.disable(99L));
        assertEquals(ErrorCode.MEMBER_DISABLED, ex.getErrorCode());
    }

    @Test
    void pageAndGetById() {
        IPage<Member> p = new Page<>(1, 10);
        when(memberMapper.selectPageWithKeyword(any(), eq("张"), eq("ACTIVE"), eq(1L))).thenReturn(p);
        assertEquals(0, service.page("张", "ACTIVE", 1L, 1, 10).getRecords().size());

        Member m = new Member();
        m.setMemberId(3L);
        m.setPhone("13800000003");
        when(memberMapper.selectById(3L)).thenReturn(m);
        assertEquals(3L, service.getById(3L).getMemberId());
        when(memberMapper.selectById(99L)).thenReturn(null);
        assertThrows(BusinessException.class, () -> service.getById(99L));
    }

    @Test
    void maskPhoneHandlesShortPhone() {
        assertEquals("123", MemberVO.maskPhone("123"));
    }

    private Coach coach(String name) {
        Coach c = new Coach();
        c.setCoachId(1L);
        c.setName(name);
        return c;
    }
}
