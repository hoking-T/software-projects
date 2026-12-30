package com.fitclub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI fitClubOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("数据驱动的智能健身俱乐部管理系统 API")
                .version("v1.0")
                .description("统一响应体 Result<T> / PageResult<T>，Bearer JWT 认证，写操作支持 Idempotency-Key"));
    }
}
