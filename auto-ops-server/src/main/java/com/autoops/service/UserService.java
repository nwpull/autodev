package com.autoops.service;

import com.autoops.dto.UserDTO;
import com.autoops.dto.UserQueryDTO;
import com.autoops.vo.UserVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 添加用户
     *
     * @param userDTO 用户信息
     * @return 用户VO
     */
    UserVO addUser(UserDTO userDTO);

    /**
     * 更新用户
     *
     * @param userDTO 用户信息
     * @return 用户VO
     */
    UserVO updateUser(UserDTO userDTO);

    /**
     * 删除用户
     *
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 根据ID获取用户详情
     *
     * @param id 用户ID
     * @return 用户VO
     */
    UserVO getUserById(Long id);

    /**
     * 分页查询用户列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    IPage<UserVO> pageUsers(UserQueryDTO queryDTO);

    /**
     * 切换用户状态
     *
     * @param id     用户ID
     * @param status 状态：1启用 0禁用
     */
    void toggleStatus(Long id, Integer status);

    /**
     * 重置密码
     *
     * @param id       用户ID
     * @param password 新密码
     */
    void resetPassword(Long id, String password);

    /**
     * 检查用户名是否已存在
     *
     * @param username 用户名
     * @return true-已存在 false-不存在
     */
    boolean isUsernameExists(String username);

    /**
     * 检查用户名是否已存在（排除指定用户）
     *
     * @param username 用户名
     * @param excludeId 排除的用户ID
     * @return true-已存在 false-不存在
     */
    boolean isUsernameExists(String username, Long excludeId);
}
