package com.autoops.controller;

import com.autoops.common.result.R;
import com.autoops.dto.RoleDTO;
import com.autoops.service.RoleService;
import com.autoops.vo.RoleVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色控制器
 */
@Slf4j
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
@Validated
public class RoleController {

    private final RoleService roleService;

    /**
     * 添加角色
     *
     * @param roleDTO 角色信息
     * @return 角色VO
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<RoleVO> addRole(@RequestBody @Validated(RoleDTO.CreateGroup.class) RoleDTO roleDTO) {
        log.info("添加角色: {}", roleDTO.getRoleName());
        RoleVO roleVO = roleService.addRole(roleDTO);
        return R.ok("添加角色成功", roleVO);
    }

    /**
     * 更新角色
     *
     * @param roleDTO 角色信息
     * @return 角色VO
     */
    @PutMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<RoleVO> updateRole(@RequestBody @Validated(RoleDTO.UpdateGroup.class) RoleDTO roleDTO) {
        log.info("更新角色: {}", roleDTO.getId());
        RoleVO roleVO = roleService.updateRole(roleDTO);
        return R.ok("更新角色成功", roleVO);
    }

    /**
     * 删除角色
     *
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<String> deleteRole(@PathVariable @NotNull(message = "角色ID不能为空") Long id) {
        log.info("删除角色: {}", id);
        roleService.deleteRole(id);
        return R.ok("删除角色成功");
    }

    /**
     * 获取角色详情
     *
     * @param id 角色ID
     * @return 角色VO
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<RoleVO> getRoleById(@PathVariable @NotNull(message = "角色ID不能为空") Long id) {
        RoleVO roleVO = roleService.getRoleById(id);
        return R.ok(roleVO);
    }

    /**
     * 获取所有角色列表
     *
     * @return 角色列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<List<RoleVO>> listRoles() {
        List<RoleVO> roles = roleService.listRoles();
        return R.ok(roles);
    }

    /**
     * 分页查询角色列表
     *
     * @param keyword 关键词（角色名称/角色标识）
     * @param status  状态
     * @param page    页码
     * @param size    每页大小
     * @return 分页结果
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<IPage<RoleVO>> pageRoles(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码必须大于等于1") Integer page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "每页大小必须大于等于1") @Max(value = 100, message = "每页大小不能超过100") Integer size) {
        IPage<RoleVO> resultPage = roleService.pageRoles(keyword, status, page, size);
        return R.ok(resultPage);
    }
}
