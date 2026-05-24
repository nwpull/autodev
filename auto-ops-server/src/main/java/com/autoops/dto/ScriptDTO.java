package com.autoops.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 脚本DTO
 */
@Data
@Schema(description = "脚本DTO")
public class ScriptDTO {

    @Schema(description = "脚本名称", required = true)
    @NotBlank(message = "脚本名称不能为空")
    @Size(max = 100, message = "脚本名称长度不能超过100")
    private String scriptName;

    @Schema(description = "脚本类型：shell/bash/python/powershell/sql", required = true)
    @NotBlank(message = "脚本类型不能为空")
    @Pattern(regexp = "^(shell|bash|python|powershell|sql)$", message = "脚本类型必须是 shell、bash、python、powershell 或 sql")
    private String scriptType;

    @Schema(description = "脚本内容", required = true)
    @NotBlank(message = "脚本内容不能为空")
    private String content;

    @Schema(description = "脚本描述")
    @Size(max = 500, message = "脚本描述长度不能超过500")
    private String description;

    @Schema(description = "状态：1启用 0禁用", defaultValue = "1")
    private Integer status;
}
