package com.fitclub.module.audit.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.common.Result;
import com.fitclub.module.audit.entity.SysOperationLog;
import com.fitclub.module.audit.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
public class OperationLogController {
    private final OperationLogService logService;

    @GetMapping("/api/admin/logs")
    public Result<IPage<SysOperationLog>> page(@RequestParam(required = false) String module,
                                               @RequestParam(required = false) Long userId,
                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
                                               @RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "20") long size) {
        return Result.ok(logService.page(module, userId, from, to, page, size));
    }
}
