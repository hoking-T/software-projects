package com.fitclub.module.audit.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.module.audit.entity.SysOperationLog;
import com.fitclub.module.audit.mapper.SysOperationLogMapper;
import com.fitclub.module.audit.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** 对应《系统实现及部署报告》2.9：独立线程池异步写日志，失败降级 WARN */
@Service
@RequiredArgsConstructor
@Slf4j
public class OperationLogServiceImpl implements OperationLogService {
    private final SysOperationLogMapper logMapper;

    @Override
    @Async("logExecutor")
    public void recordAsync(SysOperationLog entry) {
        try {
            logMapper.insert(entry);
        } catch (Exception e) {
            log.warn("审计日志写入失败: {}", e.getMessage());
        }
    }

    @Override
    public void recordLogin(String username, Long userId, boolean success, String ip, int costMs) {
        SysOperationLog entry = new SysOperationLog();
        entry.setUsername(username);
        entry.setUserId(userId);
        entry.setModule("认证");
        entry.setOperation(success ? "登录成功" : "登录失败");
        entry.setRequestUri("/api/auth/login");
        entry.setHttpMethod("POST");
        entry.setRequestParams("{\"username\":\"" + safe(username) + "\",\"password\":\"*\"}");
        entry.setIp(ip);
        entry.setStatus(success ? 200 : 401);
        entry.setCostMs(costMs);
        recordAsync(entry);
    }

    @Override
    public IPage<SysOperationLog> page(String module, Long userId, LocalDateTime from, LocalDateTime to,
                                       long page, long size) {
        var q = Wrappers.<SysOperationLog>lambdaQuery();
        if (module != null && !module.isBlank()) q.eq(SysOperationLog::getModule, module);
        if (userId != null) q.eq(SysOperationLog::getUserId, userId);
        if (from != null) q.ge(SysOperationLog::getCreateTime, from);
        if (to != null) q.le(SysOperationLog::getCreateTime, to);
        return logMapper.selectPage(new Page<>(page, size), q.orderByDesc(SysOperationLog::getLogId));
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("\"", "").replace("'", "");
    }
}
