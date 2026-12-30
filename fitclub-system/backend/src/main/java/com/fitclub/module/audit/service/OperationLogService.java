package com.fitclub.module.audit.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.module.audit.entity.SysOperationLog;

import java.time.LocalDateTime;

public interface OperationLogService {
    /** 异步写入审计日志，异常仅记录 WARN 不影响主流程 */
    void recordAsync(SysOperationLog log);

    /** 登录成功/失败由 AuthService 单独登记 */
    void recordLogin(String username, Long userId, boolean success, String ip, int costMs);

    IPage<SysOperationLog> page(String module, Long userId, LocalDateTime from, LocalDateTime to,
                                long page, long size);
}
