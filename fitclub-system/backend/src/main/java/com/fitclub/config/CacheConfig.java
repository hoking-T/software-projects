package com.fitclub.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/** 看板统计结果本地缓存 60 秒，允许最终一致以换取高峰稳定响应 */
@Configuration
public class CacheConfig {
    @Bean
    public Cache<String, Object> statsCache() {
        return Caffeine.newBuilder()
                .maximumSize(200)
                .expireAfterWrite(Duration.ofSeconds(60))
                .build();
    }
}
