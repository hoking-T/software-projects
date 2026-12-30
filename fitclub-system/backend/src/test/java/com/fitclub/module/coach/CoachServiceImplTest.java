package com.fitclub.module.coach;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.auth.entity.SysUser;
import com.fitclub.module.auth.mapper.SysRoleMapper;
import com.fitclub.module.auth.mapper.SysUserMapper;
import com.fitclub.module.coach.dto.CoachDTO;
import com.fitclub.module.coach.entity.Coach;
import com.fitclub.module.coach.mapper.CoachMapper;
import com.fitclub.module.coach.service.impl.CoachServiceImpl;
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
class CoachServiceImplTest {
    @Mock SysUserMapper userMapper;
    @Mock SysRoleMapper roleMapper;
    @Mock CoachMapper coachMapper;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks CoachServiceImpl service;

    private CoachDTO dto;

    @BeforeEach
    void setUp() {
        dto = new CoachDTO();
        dto.setName("李教练");
        dto.setGender("F");
        dto.setPhone("13900001111");
        dto.setSpecialty("瑜伽");
        dto.setHireDate(LocalDate.of(2025, 5, 1));
    }

    @Test
    void createSuccess() {
        when(userMapper.existsByUsername("13900001111")).thenReturn(0);
        when(passwordEncoder.encode("001111")).thenReturn("$2b$hash");
        when(roleMapper.selectIdByCode("COACH")).thenReturn(3L);
        Coach result = service.create(dto);
        assertEquals("ACTIVE", result.getStatus());
        assertEquals("李教练", result.getName());
        assertEquals(LocalDate.of(2025, 5, 1), result.getHireDate());
        verify(userMapper).insert(any(SysUser.class));
        verify(roleMapper).insertUserRole(any(), eq(3L));
        verify(coachMapper).insert(any(Coach.class));
    }

    @Test
    void createWithNullHireDateDefaultsToToday() {
        dto.setHireDate(null);
        when(userMapper.existsByUsername("13900001111")).thenReturn(0);
        when(passwordEncoder.encode(anyString())).thenReturn("$2b$hash");
        when(roleMapper.selectIdByCode("COACH")).thenReturn(3L);
        assertEquals(LocalDate.now(), service.create(dto).getHireDate());
    }

    @Test
    void createDuplicateUsernameRejected() {
        when(userMapper.existsByUsername("13900001111")).thenReturn(1);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.create(dto));
        assertEquals(ErrorCode.USERNAME_EXISTS, ex.getErrorCode());
    }

    @Test
    void updateSuccess() {
        Coach c = new Coach();
        c.setCoachId(1L);
        c.setUserId(2L);
        when(coachMapper.selectById(1L)).thenReturn(c);
        dto.setCoachId(1L);
        dto.setBio("国家一级教练");
        assertEquals("国家一级教练", service.update(dto).getBio());
        verify(coachMapper).updateById(c);
    }

    @Test
    void updateMissingCoachRejected() {
        dto.setCoachId(99L);
        when(coachMapper.selectById(99L)).thenReturn(null);
        assertEquals(ErrorCode.COACH_NOT_FOUND,
                assertThrows(BusinessException.class, () -> service.update(dto)).getErrorCode());
    }

    @Test
    void disableUpdatesCoachAndUser() {
        Coach c = new Coach();
        c.setCoachId(1L);
        c.setUserId(2L);
        SysUser u = new SysUser();
        u.setUserId(2L);
        when(coachMapper.selectById(1L)).thenReturn(c);
        when(userMapper.selectById(2L)).thenReturn(u);
        service.disable(1L);
        assertEquals("INACTIVE", c.getStatus());
        assertEquals(0, u.getStatus());
        verify(userMapper).updateById(u);
    }

    @Test
    void disableMissingCoachRejected() {
        when(coachMapper.selectById(99L)).thenReturn(null);
        assertEquals(ErrorCode.COACH_NOT_FOUND,
                assertThrows(BusinessException.class, () -> service.disable(99L)).getErrorCode());
    }

    @Test
    void pageWithAndWithoutKeyword() {
        IPage<Coach> p = new Page<>(1, 10);
        when(coachMapper.selectPage(any(), any())).thenReturn(p);
        assertEquals(0, service.page(1, 10, null).getRecords().size());
        assertEquals(0, service.page(1, 10, "瑜伽").getRecords().size());
        verify(coachMapper, times(2)).selectPage(any(), any());
    }
}
