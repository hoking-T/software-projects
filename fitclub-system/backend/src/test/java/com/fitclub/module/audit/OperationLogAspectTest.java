package com.fitclub.module.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.audit.annotation.OperationLog;
import com.fitclub.module.audit.aspect.OperationLogAspect;
import com.fitclub.module.audit.entity.SysOperationLog;
import com.fitclub.module.audit.service.OperationLogService;
import com.fitclub.security.LoginUser;
import com.fitclub.security.UserContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.annotation.Annotation;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OperationLogAspectTest {
    @Mock OperationLogService logService;
    @Mock ProceedingJoinPoint joinPoint;
    @Mock MethodSignature signature;
    private OperationLogAspect aspect;

    @BeforeEach
    void setUp() {
        aspect = new OperationLogAspect(logService, new ObjectMapper());
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/admin/members");
        req.addHeader("X-Forwarded-For", "10.0.0.1, 192.168.1.1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(req));
        UserContext.set(new LoginUser(1L, "admin", List.of("ADMIN")));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
        UserContext.clear();
    }

    private OperationLog logAnnotation() {
        return new OperationLog() {
            @Override public Class<? extends Annotation> annotationType() { return OperationLog.class; }
            @Override public String module() { return "会员管理"; }
            @Override public String operation() { return "新增会员"; }
        };
    }

    @Test
    void recordSuccessWithMaskedPassword() throws Throwable {
        when(joinPoint.getArgs()).thenReturn(new Object[]{java.util.Map.of("username", "u", "password", "123456")});
        when(joinPoint.proceed()).thenReturn("ok");
        assertEquals("ok", aspect.around(joinPoint, logAnnotation()));
        ArgumentCaptor<SysOperationLog> captor = ArgumentCaptor.forClass(SysOperationLog.class);
        verify(logService).recordAsync(captor.capture());
        SysOperationLog entry = captor.getValue();
        assertEquals(1L, entry.getUserId());
        assertEquals("admin", entry.getUsername());
        assertEquals("会员管理", entry.getModule());
        assertEquals("新增会员", entry.getOperation());
        assertEquals(200, entry.getStatus());
        assertEquals("10.0.0.1", entry.getIp());
        assertFalse(entry.getRequestParams().contains("123456"));
        assertTrue(entry.getRequestParams().contains("\"*\""));
    }

    @Test
    void recordBusinessExceptionStatus() throws Throwable {
        when(joinPoint.getArgs()).thenReturn(new Object[0]);
        when(joinPoint.proceed()).thenThrow(new BusinessException(ErrorCode.BOOKING_CONFLICT));
        assertThrows(BusinessException.class, () -> aspect.around(joinPoint, logAnnotation()));
        ArgumentCaptor<SysOperationLog> captor = ArgumentCaptor.forClass(SysOperationLog.class);
        verify(logService).recordAsync(captor.capture());
        assertEquals(409, captor.getValue().getStatus());
    }

    @Test
    void recordUnknownExceptionStatus() throws Throwable {
        when(joinPoint.getArgs()).thenReturn(new Object[0]);
        when(joinPoint.proceed()).thenThrow(new RuntimeException("boom"));
        assertThrows(RuntimeException.class, () -> aspect.around(joinPoint, logAnnotation()));
        ArgumentCaptor<SysOperationLog> captor = ArgumentCaptor.forClass(SysOperationLog.class);
        verify(logService).recordAsync(captor.capture());
        assertEquals(500, captor.getValue().getStatus());
    }

    @Test
    void truncateLongParams() throws Throwable {
        StringBuilder sb = new StringBuilder("\"");
        sb.append("a".repeat(1500)).append("\"");
        when(joinPoint.getArgs()).thenReturn(new Object[]{sb.toString()});
        when(joinPoint.proceed()).thenReturn(null);
        aspect.around(joinPoint, logAnnotation());
        ArgumentCaptor<SysOperationLog> captor = ArgumentCaptor.forClass(SysOperationLog.class);
        verify(logService).recordAsync(captor.capture());
        assertEquals(1000, captor.getValue().getRequestParams().length());
    }
}
