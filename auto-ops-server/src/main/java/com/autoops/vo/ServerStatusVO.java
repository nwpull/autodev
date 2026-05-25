package com.autoops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 服务器状态视图对象
 * 用于监控服务器运行状态
 */
@Data
@Schema(description = "服务器状态VO")
public class ServerStatusVO {

    /**
     * 服务器ID
     */
    @Schema(description = "服务器ID", example = "1")
    private Long serverId;

    /**
     * 服务器名称
     */
    @Schema(description = "服务器名称", example = "生产服务器01")
    private String serverName;

    /**
     * IP地址
     */
    @Schema(description = "IP地址", example = "192.168.1.100")
    private String ip;

    /**
     * 状态：1在线 0离线
     */
    @Schema(description = "状态：1在线 0离线", example = "1")
    private Integer status;

    /**
     * CPU使用率（百分比）
     */
    @Schema(description = "CPU使用率（百分比）", example = "45.5")
    private Double cpuUsage;

    /**
     * 内存使用率（百分比）
     */
    @Schema(description = "内存使用率（百分比）", example = "68.2")
    private Double memoryUsage;

    /**
     * 磁盘使用率（百分比）
     */
    @Schema(description = "磁盘使用率（百分比）", example = "55.8")
    private Double diskUsage;

    /**
     * 最后检查时间
     */
    @Schema(description = "最后检查时间", example = "2024-01-15 10:30:00")
    private LocalDateTime lastCheckTime;
}
