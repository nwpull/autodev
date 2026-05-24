package com.autoops.controller;

import com.autoops.common.result.R;
import com.autoops.dto.ScriptDTO;
import com.autoops.service.ScriptService;
import com.autoops.vo.ScriptVO;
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
 * 脚本管理控制器
 */
@Tag(name = "脚本管理", description = "脚本的增删改查、状态管理")
@RestController
@RequestMapping("/script")
@RequiredArgsConstructor
public class ScriptController {

    private final ScriptService scriptService;

    /**
     * 添加脚本
     */
    @Operation(summary = "添加脚本", description = "添加新的脚本")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<ScriptVO> addScript(@Valid @RequestBody ScriptDTO scriptDTO) {
        ScriptVO scriptVO = scriptService.addScript(scriptDTO);
        return R.ok("添加成功", scriptVO);
    }

    /**
     * 更新脚本
     */
    @Operation(summary = "更新脚本", description = "根据ID更新脚本配置")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<ScriptVO> updateScript(
            @Parameter(description = "脚本ID") @PathVariable Long id,
            @Valid @RequestBody ScriptDTO scriptDTO) {
        ScriptVO scriptVO = scriptService.updateScript(id, scriptDTO);
        return R.ok("更新成功", scriptVO);
    }

    /**
     * 删除脚本
     */
    @Operation(summary = "删除脚本", description = "根据ID删除脚本")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<String> deleteScript(
            @Parameter(description = "脚本ID") @PathVariable Long id) {
        scriptService.deleteScript(id);
        return R.ok("删除成功");
    }

    /**
     * 获取脚本详情
     */
    @Operation(summary = "获取脚本详情", description = "根据ID获取脚本详细信息")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<ScriptVO> getScriptById(
            @Parameter(description = "脚本ID") @PathVariable Long id) {
        ScriptVO scriptVO = scriptService.getScriptById(id);
        return R.ok(scriptVO);
    }

    /**
     * 获取脚本列表（不分页）
     */
    @Operation(summary = "获取脚本列表", description = "获取所有脚本列表")
    @GetMapping("/list")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<List<ScriptVO>> listScripts() {
        List<ScriptVO> list = scriptService.listScripts();
        return R.ok(list);
    }

    /**
     * 分页查询脚本列表
     */
    @Operation(summary = "分页查询脚本", description = "支持分页、关键词搜索、状态筛选、类型筛选")
    @GetMapping("/page")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<IPage<ScriptVO>> pageScripts(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小，默认10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "搜索关键词（脚本名称）") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态：1启用 0禁用") @RequestParam(required = false) Integer status,
            @Parameter(description = "脚本类型：shell/bash/python/powershell/sql") @RequestParam(required = false) String scriptType) {
        IPage<ScriptVO> pageResult = scriptService.pageScripts(page, size, keyword, status, scriptType);
        return R.ok(pageResult);
    }

    /**
     * 根据状态查询脚本列表
     */
    @Operation(summary = "根据状态查询脚本", description = "根据状态筛选脚本列表")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<List<ScriptVO>> listByStatus(
            @Parameter(description = "状态：1启用 0禁用") @PathVariable Integer status) {
        List<ScriptVO> list = scriptService.listByStatus(status);
        return R.ok(list);
    }

    /**
     * 根据脚本类型查询脚本列表
     */
    @Operation(summary = "根据类型查询脚本", description = "根据脚本类型筛选脚本列表")
    @GetMapping("/type/{scriptType}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<List<ScriptVO>> listByScriptType(
            @Parameter(description = "脚本类型：shell/bash/python/powershell/sql") @PathVariable String scriptType) {
        List<ScriptVO> list = scriptService.listByScriptType(scriptType);
        return R.ok(list);
    }

    /**
     * 切换脚本状态
     */
    @Operation(summary = "切换脚本状态", description = "启用或禁用脚本")
    @PutMapping("/{id}/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<String> toggleStatus(
            @Parameter(description = "脚本ID") @PathVariable Long id,
            @Parameter(description = "状态：1启用 0禁用") @PathVariable Integer status) {
        scriptService.toggleStatus(id, status);
        String msg = status == 1 ? "启用成功" : "禁用成功";
        return R.ok(msg);
    }

    /**
     * 根据脚本名称查询脚本
     */
    @Operation(summary = "根据名称查询脚本", description = "根据脚本名称查询脚本信息")
    @GetMapping("/name/{scriptName}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<ScriptVO> getByScriptName(
            @Parameter(description = "脚本名称") @PathVariable String scriptName) {
        ScriptVO scriptVO = scriptService.getByScriptName(scriptName);
        return R.ok(scriptVO);
    }
}
