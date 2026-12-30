package com.fitclub.module.auth;

import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.audit.service.OperationLogService;
import com.fitclub.module.auth.dto.LoginDTO;
import com.fitclub.module.auth.entity.SysUser;
import com.fitclub.module.auth.mapper.SysRoleMapper;
import com.fitclub.module.auth.mapper.SysUserMapper;
import com.fitclub.module.auth.service.impl.AuthServiceImpl;
import com.fitclub.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock SysUserMapper userMapper;
    @Mock SysRoleMapper roleMapper;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtUtil jwtUtil;
    @Mock OperationLogService operationLogService;
    @InjectMocks AuthServiceImpl service;

    @Test
    void loginSuccessIssuesToken() {
        LoginDTO dto = new LoginDTO();
        dto.setUsername("admin");
        dto.setPassword("123456");
        SysUser user = new SysUser();
        user.setUserId(1L);
        user.setUsername("admin");
        user.setPassword("$2b$hash");
        user.setStatus(1);
        when(userMapper.selectByUsername("admin")).thenReturn(user);
        when(passwordEncoder.matches("123456", "$2b$hash")).thenReturn(true);
        when(roleMapper.selectRoleCodesByUserId(1L)).thenReturn(List.of("ADMIN"));
        when(jwtUtil.createToken(1L, "admin", List.of("ADMIN"))).thenReturn("jwt-token");

        var vo = service.login(dto);
        assertEquals("jwt-token", vo.getToken());
        assertEquals(List.of("ADMIN"), vo.getRoles());
        verify(operationLogService).recordLogin(eq("admin"), eq(1L), eq(true), any(), anyInt());
    }

    @Test
    void wrongPasswordAndUnknownUserReturnSame401() {
        LoginDTO dto = new LoginDTO();
        dto.setUsername("ghost");
        dto.setPassword("wrong");
        when(userMapper.selectByUsername("ghost")).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.login(dto));
        assertEquals(ErrorCode.AUTH_FAILED, ex.getErrorCode());
        verify(operationLogService).recordLogin(eq("ghost"), isNull(), eq(false), any(), anyInt());
    }

    @Test
    void disabledAccountRejected() {
        LoginDTO dto = new LoginDTO();
        dto.setUsername("member01");
        dto.setPassword("123456");
        SysUser user = new SysUser();
        user.setStatus(0);
        when(userMapper.selectByUsername("member01")).thenReturn(user);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.login(dto));
        assertEquals(ErrorCode.AUTH_FAILED, ex.getErrorCode());
    }
}
