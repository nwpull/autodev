package com.autoops.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 定时任务DTO
 */
@Data
@Schema(description = "定时任务DTO")
public class TaskDTO {

    @Schema(description = "任务名称", required = true)
    @NotBlank(message = "任务名称不能为空")
    @Size(max = 100, message = "任务名称长度不能超过100")
    private String taskName;

    @Schema(description = "任务类型：shell/python/sql/http", required = true)
    @NotBlank(message = "任务类型不能为空")
    @Pattern(regexp = "^(shell|python|sql|http)$", message = "任务类型必须是 shell、python、sql 或 http")
    private String taskType;

    @Schema(description = "Cron表达式", required = true)
    @NotBlank(message = "Cron表达式不能为空")
    @Size(max = 100, message = "Cron表达式长度不能超过100")
    private String cronExpression;

    @Schema(description = "执行命令或脚本内容")
    private String command;

    @Schema(description = "任务参数，JSON格式")
    private String params;

    @Schema(description = "状态：1启用 0禁用", defaultValue = "1")
    private Integer status;

    @Schema(description = "任务描述")
    @Size(max = 500, message = "任务描述长度不能超过500")
    private String description;
}
