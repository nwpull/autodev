package com.autoops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 脚本VO
 */
@Data
@Schema(description = "脚本VO")
public class ScriptVO {

    @Schema(description = "脚本ID")
    private Long id;

    @Schema(description = "脚本名称")
    private String scriptName;

    @Schema(description = "脚本类型：shell/bash/python/powershell/sql")
    private String scriptType;

    @Schema(description = "脚本内容")
    private String content;

    @Schema(description = "脚本描述")
    private String description;

    @Schema(description = "状态：1启用 0禁用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
