package com.community.common;

import lombok.Getter;

/**
 * 响应状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),

    // 认证相关 1xxx
    UNAUTHORIZED(1001, "未登录或登录已过期"),
    FORBIDDEN(1002, "无权限访问"),
    TOKEN_INVALID(1003, "Token无效"),
    CODE_ERROR(1004, "验证码错误"),
    CODE_EXPIRED(1005, "验证码已过期"),

    // 用户相关 2xxx
    USER_NOT_FOUND(2001, "用户不存在"),
    USER_DISABLED(2002, "用户已被禁用"),
    PHONE_EXISTS(2003, "手机号已注册"),
    BALANCE_NOT_ENOUGH(2004, "余额不足"),
    EMAIL_EXISTS(2005, "邮箱已注册"),
    PASSWORD_ERROR(2006, "密码错误"),

    // 认证相关 3xxx
    CERT_NOT_FOUND(3001, "认证信息不存在"),
    CERT_NOT_PASSED(3002, "认证未通过"),
    DEPOSIT_NOT_PAID(3003, "保证金未缴纳"),
    ALREADY_CERTIFIED(3004, "已完成认证"),

    // 订单相关 4xxx
    ORDER_NOT_FOUND(4001, "订单不存在"),
    ORDER_STATUS_ERROR(4002, "订单状态错误"),
    CANNOT_ACCEPT_OWN_ORDER(4003, "不能接自己发布的订单"),
    ORDER_ALREADY_ACCEPTED(4004, "订单已被接单"),

    // 参数相关 5xxx
    PARAM_ERROR(5001, "参数错误"),
    FILE_UPLOAD_ERROR(5002, "文件上传失败"),

    // 系统相关 9xxx
    SYSTEM_ERROR(9001, "系统错误"),
    API_CALL_ERROR(9002, "外部API调用失败");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

}