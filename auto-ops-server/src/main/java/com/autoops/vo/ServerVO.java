package com.autoops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 服务器视图对象
 * 返回给前端，不包含敏感信息（如密码）
 */
@Data
@Schema(description = "服务器VO")
public class ServerVO {

    /**
     * 服务器ID
     */
    @Schema(description = "服务器ID", example = "1")
    private Long id;

    /**
     * 服务器名称
     */
    @Schema(description = "服务器名称", example = "生产服务器01")
    private String name;

    /**
     * IP地址
     */
    @Schema(description = "IP地址", example = "192.168.1.100")
    private String ip;

    /**
     * 端口
     */
    @Schema(description = "端口", example = "22")
    private Integer port;

    /**
     * 连接协议
     */
    @Schema(description = "连接协议：ssh/rdp/telnet", example = "ssh")
    private String protocol;

    /**
     * 操作系统
     */
    @Schema(description = "操作系统：Linux/Windows/macOS", example = "Linux")
    private String os;

    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "root")
    private String username;

    /**
     * 状态：1启用 0禁用
     */
    @Schema(description = "状态：1启用 0禁用", example = "1")
    private Integer status;

    /**
     * 描述
     */
    @Schema(description = "描述", example = "这是生产环境的主服务器")
    private String description;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2024-01-15 10:30:00")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间", example = "2024-01-15 14:20:00")
    private LocalDateTime updateTime;
}
