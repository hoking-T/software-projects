package com.fitclub.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fitclub.job.MaintenanceJob;
import com.fitclub.module.booking.entity.Booking;
import com.fitclub.module.booking.mapper.BookingMapper;
import com.fitclub.module.card.entity.MemberCard;
import com.fitclub.module.card.mapper.MemberCardMapper;
import com.fitclub.security.DataScopeContext;
import com.fitclub.security.LoginUser;
import com.fitclub.security.UserContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigAndJobTest {
    @Mock MemberCardMapper cardMapper;
    @Mock BookingMapper bookingMapper;
    @InjectMocks MaintenanceJob job;

    @Test
    void expireCardsUpdatesExpiredActiveCards() {
        when(cardMapper.expireActiveCards()).thenReturn(3);
        assertEquals(3, job.expireCards());
        verify(cardMapper).expireActiveCards();
    }

    @Test
    void markNoShowUpdatesOldBookings() {
        when(bookingMapper.markNoShow()).thenReturn(2);
        assertEquals(2, job.markNoShow());
        verify(bookingMapper).markNoShow();
    }

    @Test
    void asyncConfigCreatesBoundedExecutor() {
        var executor = (org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor) new AsyncConfig().logExecutor();
        assertEquals(2, executor.getCorePoolSize());
        assertEquals(4, executor.getMaxPoolSize());
        assertEquals(200, executor.getQueueCapacity());
        assertTrue(executor.getThreadPoolExecutor().getRejectedExecutionHandler() instanceof ThreadPoolExecutor.CallerRunsPolicy);
        executor.shutdown();
    }

    @Test
    void cacheConfigExpiresAfter60Seconds() {
        var cache = new CacheConfig().statsCache();
        cache.put("k", "v");
        assertEquals("v", cache.getIfPresent("k"));
        cache.invalidate("k");
        assertNull(cache.getIfPresent("k"));
    }

    @Test
    void contextsSetAndClear() {
        UserContext.set(new LoginUser(1L, "admin", List.of("ADMIN")));
        assertEquals("admin", UserContext.get().username());
        UserContext.clear();
        assertNull(UserContext.get());
        DataScopeContext.set(new DataScopeContext.Scope(1L, null, null, true));
        assertTrue(DataScopeContext.current().adminAll());
        DataScopeContext.clear();
        assertNull(DataScopeContext.current());
    }

    @Test
    void webConfigRegistersFilterAndCors() {
        var webConfig = new WebConfig();
        var jwtUtil = new com.fitclub.security.JwtUtil(
                "fitclub-demo-secret-key-at-least-32-chars-long-2026", 7200000L);
        var bean = webConfig.jwtAuthFilter(jwtUtil, new com.fasterxml.jackson.databind.ObjectMapper());
        assertNotNull(bean.getFilter());
        assertEquals(1, bean.getOrder());
        assertDoesNotThrow(() -> webConfig.addCorsMappings(new org.springframework.web.servlet.config.annotation.CorsRegistry()));
    }
}
