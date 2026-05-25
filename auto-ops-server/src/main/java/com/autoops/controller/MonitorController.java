package com.autoops.controller;

import com.autoops.common.result.R;
import com.autoops.dto.OperationLogQueryDTO;
import com.autoops.service.MonitorService;
import com.autoops.vo.OperationLogVO;
import com.autoops.vo.ServerStatusVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 监控管理控制器
 */
@Tag(name = "监控管理", description = "服务器状态监控、操作日志查询")
@RestController
@RequestMapping("/monitor")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;

    /**
     * 获取所有服务器状态
     */
    @Operation(summary = "获取所有服务器状态", description = "获取所有启用服务器的运行状态，包括CPU、内存、磁盘使用率")
    @GetMapping("/server/status")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<List<ServerStatusVO>> getAllServerStatus() {
        List<ServerStatusVO> statusList = monitorService.getAllServerStatus();
        return R.ok(statusList);
    }

    /**
     * 获取指定服务器状态
     */
    @Operation(summary = "获取指定服务器状态", description = "根据服务器ID获取运行状态")
    @GetMapping("/server/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<ServerStatusVO> getServerStatus(
            @Parameter(description = "服务器ID") @PathVariable Long id) {
        ServerStatusVO statusVO = monitorService.getServerStatus(id);
        return R.ok(statusVO);
    }

    /**
     * 分页查询操作日志
     */
    @Operation(summary = "分页查询操作日志", description = "支持关键词搜索、模块筛选、状态筛选、时间范围筛选")
    @GetMapping("/log/page")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<IPage<OperationLogVO>> pageOperationLogs(OperationLogQueryDTO queryDTO) {
        IPage<OperationLogVO> pageResult = monitorService.pageOperationLogs(queryDTO);
        return R.ok(pageResult);
    }

    /**
     * 获取操作日志详情
     */
    @Operation(summary = "获取操作日志详情", description = "根据日志ID获取详细信息")
    @GetMapping("/log/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<OperationLogVO> getOperationLogById(
            @Parameter(description = "日志ID") @PathVariable Long id) {
        OperationLogVO logVO = monitorService.getOperationLogById(id);
        return R.ok(logVO);
    }
}
