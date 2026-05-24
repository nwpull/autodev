package com.autoops.controller;

import com.autoops.common.result.R;
import com.autoops.dto.ServerDTO;
import com.autoops.service.ServerService;
import com.autoops.vo.ServerVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 服务器管理控制器
 */
@Tag(name = "服务器管理", description = "服务器的增删改查、状态管理")
@RestController
@RequestMapping("/server")
@RequiredArgsConstructor
public class ServerController {

    private final ServerService serverService;

    /**
     * 添加服务器
     */
    @Operation(summary = "添加服务器", description = "添加新的服务器配置")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<ServerVO> addServer(@Valid @RequestBody ServerDTO serverDTO) {
        ServerVO serverVO = serverService.addServer(serverDTO);
        return R.ok("添加成功", serverVO);
    }

    /**
     * 更新服务器
     */
    @Operation(summary = "更新服务器", description = "根据ID更新服务器配置")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<ServerVO> updateServer(
            @Parameter(description = "服务器ID") @PathVariable Long id,
            @Valid @RequestBody ServerDTO serverDTO) {
        ServerVO serverVO = serverService.updateServer(id, serverDTO);
        return R.ok("更新成功", serverVO);
    }

    /**
     * 删除服务器
     */
    @Operation(summary = "删除服务器", description = "根据ID删除服务器")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<String> deleteServer(
            @Parameter(description = "服务器ID") @PathVariable Long id) {
        serverService.deleteServer(id);
        return R.ok("删除成功");
    }

    /**
     * 获取服务器详情
     */
    @Operation(summary = "获取服务器详情", description = "根据ID获取服务器详细信息")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<ServerVO> getServerById(
            @Parameter(description = "服务器ID") @PathVariable Long id) {
        ServerVO serverVO = serverService.getServerById(id);
        return R.ok(serverVO);
    }

    /**
     * 获取服务器列表（不分页）
     */
    @Operation(summary = "获取服务器列表", description = "获取所有服务器列表")
    @GetMapping("/list")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<List<ServerVO>> listServers() {
        List<ServerVO> list = serverService.listServers();
        return R.ok(list);
    }

    /**
     * 分页查询服务器列表
     */
    @Operation(summary = "分页查询服务器", description = "支持分页、关键词搜索、状态筛选、协议筛选")
    @GetMapping("/page")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<IPage<ServerVO>> pageServers(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小，默认10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "搜索关键词（名称或IP）") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态：1启用 0禁用") @RequestParam(required = false) Integer status,
            @Parameter(description = "协议类型：ssh/rdp/telnet") @RequestParam(required = false) String protocol) {
        IPage<ServerVO> pageResult = serverService.pageServers(page, size, keyword, status, protocol);
        return R.ok(pageResult);
    }

    /**
     * 根据状态查询服务器列表
     */
    @Operation(summary = "根据状态查询服务器", description = "根据状态筛选服务器列表")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<List<ServerVO>> listByStatus(
            @Parameter(description = "状态：1启用 0禁用") @PathVariable Integer status) {
        List<ServerVO> list = serverService.listByStatus(status);
        return R.ok(list);
    }

    /**
     * 切换服务器状态
     */
    @Operation(summary = "切换服务器状态", description = "启用或禁用服务器")
    @PutMapping("/{id}/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<String> toggleStatus(
            @Parameter(description = "服务器ID") @PathVariable Long id,
            @Parameter(description = "状态：1启用 0禁用") @PathVariable Integer status) {
        serverService.toggleStatus(id, status);
        String msg = status == 1 ? "启用成功" : "禁用成功";
        return R.ok(msg);
    }

    /**
     * 根据IP查询服务器
     */
    @Operation(summary = "根据IP查询服务器", description = "根据IP地址查询服务器信息")
    @GetMapping("/ip/{ip}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<ServerVO> getByIp(
            @Parameter(description = "IP地址") @PathVariable String ip) {
        ServerVO serverVO = serverService.getByIp(ip);
        return R.ok(serverVO);
    }
}
