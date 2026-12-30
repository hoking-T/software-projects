package com.fitclub.common;

import lombok.Data;

import java.time.LocalDateTime;

/** 统一响应体 Result&lt;T&gt;：{code, message, data, timestamp} */
@Data
public class Result<T> {
    private String code;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = "OK";
        r.message = "success";
        r.data = data;
        r.timestamp = LocalDateTime.now();
        return r;
    }

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> fail(ErrorCode errorCode) {
        return fail(errorCode, errorCode.getMessage());
    }

    public static <T> Result<T> fail(ErrorCode errorCode, String message) {
        Result<T> r = new Result<>();
        r.code = errorCode.name();
        r.message = message;
        r.timestamp = LocalDateTime.now();
        return r;
    }
}
