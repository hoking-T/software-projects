package com.fitclub.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** 统一错误码：名称与 HTTP 状态码保持一致语义 */
@Getter
public enum ErrorCode {
    OK(HttpStatus.OK, "成功"),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "参数校验失败"),
    AUTH_FAILED(HttpStatus.UNAUTHORIZED, "用户名或密码错误"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "未登录或令牌已过期"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "无权限访问该资源"),
    USERNAME_EXISTS(HttpStatus.CONFLICT, "用户名已存在"),
    PHONE_EXISTS(HttpStatus.CONFLICT, "手机号已存在"),
    RESOURCE_IN_USE(HttpStatus.CONFLICT, "资源已被引用，禁止删除"),
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "缴费订单不存在"),
    ORDER_STATUS_INVALID(HttpStatus.CONFLICT, "订单状态不允许该操作"),
    PAY_GATEWAY_ERROR(HttpStatus.BAD_GATEWAY, "模拟支付网关处理失败"),
    CARD_INVALID(HttpStatus.BAD_REQUEST, "会员卡无效或已过期，请先缴费续卡"),
    MEMBER_DISABLED(HttpStatus.FORBIDDEN, "会员不存在或已停用"),
    COACH_NOT_FOUND(HttpStatus.NOT_FOUND, "教练不存在或已停用"),
    ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "健身项目不存在或已停用"),
    BOOKING_NOT_FOUND(HttpStatus.NOT_FOUND, "预约不存在或不属于当前会员"),
    BOOKING_CONFLICT(HttpStatus.CONFLICT, "该时段已被预约，请选择其他时段"),
    BOOKING_FULL(HttpStatus.CONFLICT, "该时段预约人数已满，请选择其他时段"),
    CANCEL_NOT_ALLOWED(HttpStatus.CONFLICT, "预约开始不足 2 小时或状态不允许取消"),
    INVALID_BOOKING_STATUS(HttpStatus.CONFLICT, "预约状态不允许打卡"),
    CHECKIN_WINDOW_CLOSED(HttpStatus.CONFLICT, "当前不在打卡时间内（开始前 30 分钟至结束后 30 分钟）"),
    EQUIPMENT_UNAVAILABLE(HttpStatus.CONFLICT, "所选器械当前不可用，请更换器械或稍后再试"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "系统内部错误");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
