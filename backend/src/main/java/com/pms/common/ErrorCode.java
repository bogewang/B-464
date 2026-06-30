package com.pms.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    // 通用错误
    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "系统内部错误"),

    // 业务错误 1000-1999
    DATA_NOT_EXIST(1001, "数据不存在"),
    DATA_ALREADY_EXIST(1002, "数据已存在"),
    CODE_ALREADY_EXIST(1003, "编码已存在"),
    NAME_ALREADY_EXIST(1004, "名称已存在"),
    OPERATION_FAILED(1005, "操作失败"),

    // 用户相关 2000-2999
    USER_NOT_EXIST(2001, "用户不存在"),
    USER_ALREADY_EXIST(2002, "用户已存在"),
    USERNAME_ALREADY_EXIST(2003, "用户名已存在"),
    PASSWORD_ERROR(2004, "密码错误"),
    USER_DISABLED(2005, "用户已禁用"),

    // 角色权限相关 3000-3999
    ROLE_NOT_EXIST(3001, "角色不存在"),
    ROLE_ALREADY_EXIST(3002, "角色已存在"),
    PERMISSION_NOT_EXIST(3003, "权限不存在"),
    NO_PERMISSION(3004, "无权限操作"),

    // 项目相关 4000-4999
    PROJECT_NOT_EXIST(4001, "项目不存在"),
    PROJECT_ALREADY_EXIST(4002, "项目已存在"),
    PROJECT_CODE_EXIST(4003, "项目编码已存在"),

    // 文件相关 5000-5999
    FILE_NOT_EXIST(5001, "文件不存在"),
    FILE_UPLOAD_FAILED(5002, "文件上传失败"),
    FILE_DOWNLOAD_FAILED(5003, "文件下载失败"),
    FILE_TYPE_NOT_ALLOWED(5004, "文件类型不允许"),
    FILE_SIZE_EXCEEDED(5005, "文件大小超限");

    private final int code;
    private final String message;
}
