package com.fishery.common.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),

    CERTIFICATE_EXPIRED(1001, "证书已过期"),
    CERTIFICATE_INVALID(1002, "证书无效"),
    QUALIFICATION_NOT_MATCH(1003, "资质不符"),
    BLACKLIST_BLOCKED(1004, "黑名单拦截"),
    FORBIDDEN_SEASON(1005, "禁渔期禁止出海"),
    FORBIDDEN_AREA(1006, "禁渔区禁止作业"),

    VOYAGE_STATUS_ERROR(2001, "航次状态错误"),
    VOYAGE_TRANSITION_INVALID(2002, "状态流转不合法"),
    VOYAGE_NOT_EXIST(2003, "航次不存在"),

    POSITION_OUT_OF_BOUNDS(3001, "越界进入敏感海域"),
    SOS_TRIGGERED(3002, "SOS求救信号已触发"),

    CATCH_ILLEGAL_SOURCE(4001, "渔获来源不合法"),
    CATCH_DUPLICATE_RECORD(4002, "渔获记录已存在"),

    VIOLATION_EXISTS(5001, "存在未处理违规记录"),
    CREDIT_INSUFFICIENT(5002, "信用分不足"),

    RULE_EXECUTION_ERROR(6001, "规则执行失败"),
    RULE_NOT_FOUND(6002, "规则不存在");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
