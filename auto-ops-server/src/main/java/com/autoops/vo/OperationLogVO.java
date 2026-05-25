package com.autoops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志视图对象
 * 用于展示操作日志信息
 */
@Data
@Schema(description = "操作日志VO")
public class OperationLogVO {

    /**
     * 日志ID
     */
    @Schema(description = "日志ID", example = "1")
    private Long id;

    /**
     * 操作用户ID
     */
    @Schema(description = "操作用户ID", example = "1")
    private Long userId;

    /**
     * 操作用户名
     */
    @Schema(description = "操作用户名", example = "admin")
    private String operator;

    /**
     * 操作模块
     */
    @Schema(description = "操作模块", example = "用户管理")
    private String module;

    /**
     * 操作内容
     */
    @Schema(description = "操作内容", example = "新增用户")
    private String operation;

    /**
     * 请求方法
     */
    @Schema(description = "请求方法", example = "POST /api/user")
    private String method;

    /**
     * 请求URL
     */
    @Schema(description = "请求URL", example = "/api/user")
    private String requestUrl;

    /**
     * 请求参数
     */
    @Schema(description = "请求参数", example = "{\"username\":\"test\"}")
    private String params;

    /**
     * 返回结果
     */
    @Schema(description = "返回结果")
    private String responseResult;

    /**
     * IP地址
     */
    @Schema(description = "IP地址", example = "192.168.1.100")
    private String ip;

    /**
     * 操作状态：1成功 0失败
     */
    @Schema(description = "操作状态：1成功 0失败", example = "1")
    private Integer status;

    /**
     * 错误信息
     */
    @Schema(description = "错误信息")
    private String errorMsg;

    /**
     * 执行耗时（毫秒）
     */
    @Schema(description = "执行耗时（毫秒）", example = "150")
    private Long duration;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2024-01-15 10:30:00")
    private LocalDateTime createTime;
}
