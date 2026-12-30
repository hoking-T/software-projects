package com.fitclub.module.audit.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_operation_log")
public class SysOperationLog {
    @TableId
    private Long logId;
    private Long userId;
    private String username;
    private String module;
    private String operation;
    private String requestUri;
    private String httpMethod;
    private String requestParams;
    private String ip;
    private Integer status;
    private Integer costMs;
    private LocalDateTime createTime;
}
