package com.autoops.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志查询DTO
 * 用于日志查询条件封装
 */
@Data
@Schema(description = "操作日志查询DTO")
public class OperationLogQueryDTO {

    /**
     * 关键词（操作用户名/操作内容）
     */
    @Schema(description = "关键词（操作用户名/操作内容）", example = "admin")
    private String keyword;

    /**
     * 操作模块
     */
    @Schema(description = "操作模块", example = "用户管理")
    private String module;

    /**
     * 操作用户名
     */
    @Schema(description = "操作用户名", example = "admin")
    private String operator;

    /**
     * 操作状态：1成功 0失败
     */
    @Schema(description = "操作状态：1成功 0失败", example = "1")
    private Integer status;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间", example = "2024-01-01 00:00:00")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间", example = "2024-01-31 23:59:59")
    private LocalDateTime endTime;

    /**
     * 页码（从1开始）
     */
    @Min(value = 1, message = "页码必须大于等于1")
    @Schema(description = "页码（从1开始）", example = "1")
    private Integer page = 1;

    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页大小必须大于等于1")
    @Max(value = 100, message = "每页大小不能超过100")
    @Schema(description = "每页大小", example = "10")
    private Integer size = 10;
}
