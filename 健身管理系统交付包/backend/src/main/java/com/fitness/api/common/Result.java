package com.fitness.api.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 统一响应结构 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private int code;      // 0 成功，非 0 失败
    private String msg;    // 提示信息
    private T data;        // 业务数据

    public static <T> Result<T> ok(T data) {
        return new Result<>(0, "ok", data);
    }

    public static <T> Result<T> ok() {
        return new Result<>(0, "ok", null);
    }

    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }
}
