package com.fitclub.module.audit;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.module.audit.entity.SysOperationLog;
import com.fitclub.module.audit.mapper.SysOperationLogMapper;
import com.fitclub.module.audit.service.impl.OperationLogServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OperationLogServiceImplTest {
    @Mock SysOperationLogMapper logMapper;
    @InjectMocks OperationLogServiceImpl service;

    @Test
    void recordAsyncInsertsEntry() {
        SysOperationLog entry = new SysOperationLog();
        service.recordAsync(entry);
        verify(logMapper).insert(entry);
    }

    @Test
    void recordAsyncSwallowsFailure() {
        doThrow(new RuntimeException("db down")).when(logMapper).insert(any(SysOperationLog.class));
        assertDoesNotThrow(() -> service.recordAsync(new SysOperationLog()));
    }

    @Test
    void recordLoginSuccessAndFailure() {
        service.recordLogin("admin", 1L, true, "127.0.0.1", 12);
        service.recordLogin("ghost", null, false, "127.0.0.1", 5);
        verify(logMapper, times(2)).insert(any(SysOperationLog.class));
    }

    @Test
    void pageWithFilters() {
        IPage<SysOperationLog> p = new Page<>(1, 10);
        when(logMapper.selectPage(any(), any())).thenReturn(p);
        assertSame(p, service.page("认证", 1L, LocalDateTime.now().minusDays(1), LocalDateTime.now(), 1, 10));
        assertSame(p, service.page(null, null, null, null, 1, 10));
    }
}
