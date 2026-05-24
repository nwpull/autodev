package com.autoops.controller;

import com.autoops.common.result.R;
import com.autoops.dto.UserDTO;
import com.autoops.dto.UserQueryDTO;
import com.autoops.service.UserService;
import com.autoops.vo.UserVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    /**
     * 添加用户
     *
     * @param userDTO 用户信息
     * @return 用户VO
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<UserVO> addUser(@RequestBody @Validated(UserDTO.CreateGroup.class) UserDTO userDTO) {
        log.info("添加用户: {}", userDTO.getUsername());
        UserVO userVO = userService.addUser(userDTO);
        return R.ok("添加用户成功", userVO);
    }

    /**
     * 更新用户
     *
     * @param userDTO 用户信息
     * @return 用户VO
     */
    @PutMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<UserVO> updateUser(@RequestBody @Validated(UserDTO.UpdateGroup.class) UserDTO userDTO) {
        log.info("更新用户: {}", userDTO.getId());
        UserVO userVO = userService.updateUser(userDTO);
        return R.ok("更新用户成功", userVO);
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<String> deleteUser(@PathVariable @NotNull(message = "用户ID不能为空") Long id) {
        log.info("删除用户: {}", id);
        userService.deleteUser(id);
        return R.ok("删除用户成功");
    }

    /**
     * 获取用户详情
     *
     * @param id 用户ID
     * @return 用户VO
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<UserVO> getUserById(@PathVariable @NotNull(message = "用户ID不能为空") Long id) {
        UserVO userVO = userService.getUserById(id);
        return R.ok(userVO);
    }

    /**
     * 分页查询用户列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<IPage<UserVO>> pageUsers(@Valid UserQueryDTO queryDTO) {
        IPage<UserVO> page = userService.pageUsers(queryDTO);
        return R.ok(page);
    }

    /**
     * 切换用户状态
     *
     * @param id     用户ID
     * @param status 状态：1启用 0禁用
     * @return 操作结果
     */
    @PutMapping("/{id}/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<String> toggleStatus(
            @PathVariable @NotNull(message = "用户ID不能为空") Long id,
            @PathVariable @NotNull(message = "状态不能为空") Integer status) {
        log.info("切换用户状态: {}, status={}", id, status);
        userService.toggleStatus(id, status);
        return R.ok("操作成功");
    }

    /**
     * 重置密码
     *
     * @param id       用户ID
     * @param password 新密码
     * @return 操作结果
     */
    @PutMapping("/{id}/password")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<String> resetPassword(
            @PathVariable @NotNull(message = "用户ID不能为空") Long id,
            @RequestParam @NotBlank(message = "密码不能为空") String password) {
        log.info("重置用户密码: {}", id);
        userService.resetPassword(id, password);
        return R.ok("重置密码成功");
    }
}
