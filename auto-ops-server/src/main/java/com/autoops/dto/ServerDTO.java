package com.autoops.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 服务器数据传输对象
 * 用于添加和更新服务器
 */
@Data
@Schema(description = "服务器DTO")
public class ServerDTO {

    /**
     * 服务器名称
     */
    @NotBlank(message = "服务器名称不能为空")
    @Size(max = 100, message = "服务器名称长度不能超过100个字符")
    @Schema(description = "服务器名称", example = "生产服务器01", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * IP地址
     */
    @NotBlank(message = "IP地址不能为空")
    @Pattern(regexp = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$",
            message = "IP地址格式不正确")
    @Schema(description = "IP地址", example = "192.168.1.100", requiredMode = Schema.RequiredMode.REQUIRED)
    private String ip;

    /**
     * 端口
     */
    @NotNull(message = "端口不能为空")
    @Min(value = 1, message = "端口最小值为1")
    @Max(value = 65535, message = "端口最大值为65535")
    @Schema(description = "端口", example = "22", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer port;

    /**
     * 连接协议
     */
    @NotBlank(message = "连接协议不能为空")
    @Pattern(regexp = "^(?i)(ssh|rdp|telnet)$", message = "协议类型必须是 ssh、rdp 或 telnet")
    @Schema(description = "连接协议：ssh/rdp/telnet", example = "ssh", requiredMode = Schema.RequiredMode.REQUIRED)
    private String protocol;

    /**
     * 操作系统
     */
    @NotBlank(message = "操作系统不能为空")
    @Pattern(regexp = "^(Linux|Windows|macOS)$", message = "操作系统必须是 Linux、Windows 或 macOS")
    @Schema(description = "操作系统：Linux/Windows/macOS", example = "Linux", requiredMode = Schema.RequiredMode.REQUIRED)
    private String os;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名长度不能超过50个字符")
    @Schema(description = "用户名", example = "root", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 1, max = 255, message = "密码长度必须在1-255个字符之间")
    @Schema(description = "密码", example = "password123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    /**
     * 描述
     */
    @Size(max = 500, message = "描述长度不能超过500个字符")
    @Schema(description = "描述", example = "这是生产环境的主服务器")
    private String description;
}
