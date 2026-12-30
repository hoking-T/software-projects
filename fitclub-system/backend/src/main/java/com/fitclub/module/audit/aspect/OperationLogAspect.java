package com.fitclub.module.audit.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitclub.common.BusinessException;
import com.fitclub.module.audit.annotation.OperationLog;
import com.fitclub.module.audit.entity.SysOperationLog;
import com.fitclub.module.audit.service.OperationLogService;
import com.fitclub.security.LoginUser;
import com.fitclub.security.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** 环绕通知：在 finally 中登记日志，保证业务异常时也留下审计记录 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class OperationLogAspect {
    private static final Set<String> SENSITIVE = Set.of("password", "oldPassword", "newPassword", "token");
    private final OperationLogService logService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        int status = 200;
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            status = e instanceof BusinessException be
                    ? be.getErrorCode().getStatus().value() : 500;
            throw e;
        } finally {
            try {
                logService.recordAsync(build(joinPoint, opLog, status, (int) (System.currentTimeMillis() - start)));
            } catch (Exception e) {
                log.warn("构建审计日志失败: {}", e.getMessage());
            }
        }
    }

    private SysOperationLog build(ProceedingJoinPoint jp, OperationLog opLog, int status, int costMs) {
        SysOperationLog entry = new SysOperationLog();
        LoginUser user = UserContext.get();
        if (user != null) {
            entry.setUserId(user.userId());
            entry.setUsername(user.username());
        }
        entry.setModule(opLog.module());
        entry.setOperation(opLog.operation());
        entry.setStatus(status);
        entry.setCostMs(costMs);

        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest req = attrs.getRequest();
            entry.setRequestUri(req.getRequestURI());
            entry.setHttpMethod(req.getMethod());
            entry.setIp(clientIp(req));
        }
        String params = mask(Arrays.stream(jp.getArgs())
                .filter(a -> !(a instanceof HttpServletRequest))
                .map(this::toJson).collect(Collectors.joining(",")));
        entry.setRequestParams(params.length() > 1000 ? params.substring(0, 1000) : params);
        return entry;
    }

    private String toJson(Object arg) {
        try {
            return objectMapper.writeValueAsString(arg);
        } catch (Exception e) {
            return String.valueOf(arg);
        }
    }

    /** 敏感字段掩码：password / oldPassword / newPassword / token -> "*" */
    private String mask(String json) {
        String result = json;
        for (String key : SENSITIVE) {
            result = result.replaceAll("(\"" + key + "\"\\s*:\\s*)\"[^\"]*\"", "$1\"*\"");
        }
        return result;
    }

    private String clientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        return xff == null || xff.isBlank() ? req.getRemoteAddr() : xff.split(",")[0].trim();
    }
}
