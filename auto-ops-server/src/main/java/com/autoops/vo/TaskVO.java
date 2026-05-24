package com.autoops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 定时任务VO
 */
@Data
@Schema(description = "定时任务VO")
public class TaskVO {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "任务类型：shell/python/sql/http")
    private String taskType;

    @Schema(description = "Cron表达式")
    private String cronExpression;

    @Schema(description = "执行命令或脚本内容")
    private String command;

    @Schema(description = "任务参数，JSON格式")
    private String params;

    @Schema(description = "状态：1启用 0禁用")
    private Integer status;

    @Schema(description = "任务描述")
    private String description;

    @Schema(description = "上次执行时间")
    private LocalDateTime lastExecuteTime;

    @Schema(description = "下次执行时间")
    private LocalDateTime nextExecuteTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
