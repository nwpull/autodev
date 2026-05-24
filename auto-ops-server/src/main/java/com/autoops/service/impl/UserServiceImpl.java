package com.autoops.service.impl;

import com.autoops.common.exception.BusinessException;
import com.autoops.common.result.ResultCode;
import com.autoops.dto.UserDTO;
import com.autoops.dto.UserQueryDTO;
import com.autoops.entity.SysRole;
import com.autoops.entity.SysUser;
import com.autoops.entity.SysUserRole;
import com.autoops.mapper.SysRoleMapper;
import com.autoops.mapper.SysUserMapper;
import com.autoops.mapper.SysUserRoleMapper;
import com.autoops.service.UserService;
import com.autoops.vo.RoleVO;
import com.autoops.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO addUser(UserDTO userDTO) {
        // 检查用户名是否已存在
        if (isUsernameExists(userDTO.getUsername())) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        // 创建用户实体
        SysUser user = new SysUser();
        BeanUtils.copyProperties(userDTO, user);

        // 加密密码
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));

        // 保存用户
        userMapper.insert(user);

        // 保存用户角色关联
        saveUserRoles(user.getId(), userDTO.getRoleIds());

        log.info("添加用户成功: {}", user.getUsername());
        return getUserById(user.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateUser(UserDTO userDTO) {
        if (userDTO.getId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户ID不能为空");
        }

        // 检查用户是否存在
        SysUser existingUser = userMapper.selectById(userDTO.getId());
        if (existingUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 检查用户名是否已被其他用户使用
        if (StringUtils.hasText(userDTO.getUsername()) &&
                !userDTO.getUsername().equals(existingUser.getUsername())) {
            if (isUsernameExists(userDTO.getUsername(), userDTO.getId())) {
                throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
            }
        }

        // 更新用户实体
        SysUser user = new SysUser();
        BeanUtils.copyProperties(userDTO, user);

        // 如果密码不为空，则加密更新
        if (StringUtils.hasText(userDTO.getPassword())) {
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        } else {
            user.setPassword(null); // 不更新密码
        }

        // 更新用户
        userMapper.updateById(user);

        // 更新用户角色关联
        if (userDTO.getRoleIds() != null) {
            // 删除原有角色关联
            LambdaQueryWrapper<SysUserRole> wrapper = Wrappers.lambdaQuery();
            wrapper.eq(SysUserRole::getUserId, userDTO.getId());
            userRoleMapper.delete(wrapper);

            // 保存新的角色关联
            saveUserRoles(userDTO.getId(), userDTO.getRoleIds());
        }

        log.info("更新用户成功: {}", userDTO.getId());
        return getUserById(userDTO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        // 检查用户是否存在
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 删除用户角色关联
        LambdaQueryWrapper<SysUserRole> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(SysUserRole::getUserId, id);
        userRoleMapper.delete(wrapper);

        // 删除用户（逻辑删除）
        userMapper.deleteById(id);

        log.info("删除用户成功: {}", id);
    }

    @Override
    public UserVO getUserById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        return convertToVO(user);
    }

    @Override
    public IPage<UserVO> pageUsers(UserQueryDTO queryDTO) {
        // 构建查询条件
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.lambdaQuery();

        // 关键词搜索（用户名/昵称/邮箱/手机号）
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            String keyword = queryDTO.getKeyword();
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or()
                    .like(SysUser::getNickname, keyword)
                    .or()
                    .like(SysUser::getEmail, keyword)
                    .or()
                    .like(SysUser::getPhone, keyword));
        }

        // 状态筛选
        if (queryDTO.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, queryDTO.getStatus());
        }

        // 按创建时间倒序
        wrapper.orderByDesc(SysUser::getCreateTime);

        // 执行分页查询
        Page<SysUser> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        IPage<SysUser> userPage = userMapper.selectPage(page, wrapper);

        // 转换为VO
        List<UserVO> records = userPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<UserVO> resultPage = new Page<>();
        resultPage.setCurrent(userPage.getCurrent());
        resultPage.setSize(userPage.getSize());
        resultPage.setTotal(userPage.getTotal());
        resultPage.setPages(userPage.getPages());
        resultPage.setRecords(records);

        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        // 检查用户是否存在
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 验证状态值
        if (status != 0 && status != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "状态值只能是0或1");
        }

        // 更新状态
        SysUser updateUser = new SysUser();
        updateUser.setId(id);
        updateUser.setStatus(status);
        userMapper.updateById(updateUser);

        log.info("切换用户状态成功: {}, status={}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, String password) {
        // 检查用户是否存在
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 验证密码长度
        if (!StringUtils.hasText(password) || password.length() < 6 || password.length() > 20) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "密码长度必须在6-20个字符之间");
        }

        // 更新密码
        SysUser updateUser = new SysUser();
        updateUser.setId(id);
        updateUser.setPassword(passwordEncoder.encode(password));
        userMapper.updateById(updateUser);

        log.info("重置用户密码成功: {}", id);
    }

    @Override
    public boolean isUsernameExists(String username) {
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(SysUser::getUsername, username);
        return userMapper.selectCount(wrapper) > 0;
    }

    @Override
    public boolean isUsernameExists(String username, Long excludeId) {
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(SysUser::getUsername, username)
                .ne(SysUser::getId, excludeId);
        return userMapper.selectCount(wrapper) > 0;
    }

    /**
     * 保存用户角色关联
     *
     * @param userId  用户ID
     * @param roleIds 角色ID列表
     */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }

        List<SysUserRole> userRoles = roleIds.stream()
                .map(roleId -> {
                    SysUserRole userRole = new SysUserRole();
                    userRole.setUserId(userId);
                    userRole.setRoleId(roleId);
                    return userRole;
                })
                .collect(Collectors.toList());

        for (SysUserRole userRole : userRoles) {
            userRoleMapper.insert(userRole);
        }
    }

    /**
     * 转换为VO
     *
     * @param user 用户实体
     * @return 用户VO
     */
    private UserVO convertToVO(SysUser user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);

        // 查询用户角色
        LambdaQueryWrapper<SysUserRole> userRoleWrapper = Wrappers.lambdaQuery();
        userRoleWrapper.eq(SysUserRole::getUserId, user.getId());
        List<SysUserRole> userRoles = userRoleMapper.selectList(userRoleWrapper);

        if (!CollectionUtils.isEmpty(userRoles)) {
            List<Long> roleIds = userRoles.stream()
                    .map(SysUserRole::getRoleId)
                    .collect(Collectors.toList());

            List<SysRole> roles = roleMapper.selectBatchIds(roleIds);
            List<RoleVO> roleVOs = roles.stream().map(role -> {
                RoleVO roleVO = new RoleVO();
                BeanUtils.copyProperties(role, roleVO);
                return roleVO;
            }).collect(Collectors.toList());

            vo.setRoles(roleVOs);
        } else {
            vo.setRoles(new ArrayList<>());
        }

        return vo;
    }
}
