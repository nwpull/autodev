package com.autoops.controller;

import com.autoops.common.result.R;
import com.autoops.dto.TaskDTO;
import com.autoops.service.TaskService;
import com.autoops.vo.TaskVO;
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
 * 定时任务管理控制器
 */
@Tag(name = "定时任务管理", description = "定时任务的增删改查、状态管理")
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    /**
     * 添加定时任务
     */
    @Operation(summary = "添加定时任务", description = "添加新的定时任务配置")
    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<TaskVO> addTask(@Valid @RequestBody TaskDTO taskDTO) {
        TaskVO taskVO = taskService.addTask(taskDTO);
        return R.ok("添加成功", taskVO);
    }

    /**
     * 更新定时任务
     */
    @Operation(summary = "更新定时任务", description = "根据ID更新定时任务配置")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<TaskVO> updateTask(
            @Parameter(description = "任务ID") @PathVariable Long id,
            @Valid @RequestBody TaskDTO taskDTO) {
        TaskVO taskVO = taskService.updateTask(id, taskDTO);
        return R.ok("更新成功", taskVO);
    }

    /**
     * 删除定时任务
     */
    @Operation(summary = "删除定时任务", description = "根据ID删除定时任务")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<String> deleteTask(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        taskService.deleteTask(id);
        return R.ok("删除成功");
    }

    /**
     * 获取定时任务详情
     */
    @Operation(summary = "获取定时任务详情", description = "根据ID获取定时任务详细信息")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<TaskVO> getTaskById(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        TaskVO taskVO = taskService.getTaskById(id);
        return R.ok(taskVO);
    }

    /**
     * 获取定时任务列表（不分页）
     */
    @Operation(summary = "获取定时任务列表", description = "获取所有定时任务列表")
    @GetMapping("/list")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<List<TaskVO>> listTasks() {
        List<TaskVO> list = taskService.listTasks();
        return R.ok(list);
    }

    /**
     * 分页查询定时任务列表
     */
    @Operation(summary = "分页查询定时任务", description = "支持分页、关键词搜索、状态筛选、类型筛选")
    @GetMapping("/page")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<IPage<TaskVO>> pageTasks(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小，默认10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "搜索关键词（任务名称）") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态：1启用 0禁用") @RequestParam(required = false) Integer status,
            @Parameter(description = "任务类型：shell/python/sql/http") @RequestParam(required = false) String taskType) {
        IPage<TaskVO> pageResult = taskService.pageTasks(page, size, keyword, status, taskType);
        return R.ok(pageResult);
    }

    /**
     * 根据状态查询定时任务列表
     */
    @Operation(summary = "根据状态查询定时任务", description = "根据状态筛选定时任务列表")
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<List<TaskVO>> listByStatus(
            @Parameter(description = "状态：1启用 0禁用") @PathVariable Integer status) {
        List<TaskVO> list = taskService.listByStatus(status);
        return R.ok(list);
    }

    /**
     * 根据任务类型查询定时任务列表
     */
    @Operation(summary = "根据类型查询定时任务", description = "根据任务类型筛选定时任务列表")
    @GetMapping("/type/{taskType}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<List<TaskVO>> listByTaskType(
            @Parameter(description = "任务类型：shell/python/sql/http") @PathVariable String taskType) {
        List<TaskVO> list = taskService.listByTaskType(taskType);
        return R.ok(list);
    }

    /**
     * 切换定时任务状态
     */
    @Operation(summary = "切换定时任务状态", description = "启用或禁用定时任务")
    @PutMapping("/{id}/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public R<String> toggleStatus(
            @Parameter(description = "任务ID") @PathVariable Long id,
            @Parameter(description = "状态：1启用 0禁用") @PathVariable Integer status) {
        taskService.toggleStatus(id, status);
        String msg = status == 1 ? "启用成功" : "禁用成功";
        return R.ok(msg);
    }
}
