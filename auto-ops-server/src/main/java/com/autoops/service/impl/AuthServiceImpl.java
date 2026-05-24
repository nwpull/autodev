package com.autoops.service.impl;

import com.autoops.common.exception.BusinessException;
import com.autoops.common.result.ResultCode;
import com.autoops.dto.LoginRequest;
import com.autoops.dto.RegisterRequest;
import com.autoops.entity.SysRole;
import com.autoops.entity.SysUser;
import com.autoops.entity.SysUserRole;
import com.autoops.mapper.SysRoleMapper;
import com.autoops.mapper.SysUserMapper;
import com.autoops.mapper.SysUserRoleMapper;
import com.autoops.security.JwtTokenProvider;
import com.autoops.security.SysUserDetails;
import com.autoops.security.TokenBlacklistService;
import com.autoops.service.AuthService;
import com.autoops.vo.LoginVO;
import com.autoops.vo.UserInfoVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    public LoginVO login(LoginRequest request) {
        // 查询用户
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        if (user.getStatus() != 1) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        // 查询角色
        List<String> roles = sysUserMapper.selectRoleKeysByUserId(user.getId());

        // 生成 Token
        String token = jwtTokenProvider.generateToken(user.getUsername(), roles);

        // 构建返回
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserInfo(buildUserInfoVO(user, roles));

        return loginVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        // 检查用户名是否已存在
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail() != null ? request.getEmail() : "");
        user.setPhone(request.getPhone() != null ? request.getPhone() : "");
        user.setStatus(1);
        sysUserMapper.insert(user);

        // 分配默认角色（普通用户）
        SysRole defaultRole = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleKey, "USER")
        );
        if (defaultRole != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(defaultRole.getId());
            sysUserRoleMapper.insert(userRole);
        }
    }

    @Override
    public UserInfoVO getCurrentUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        SysUserDetails userDetails = (SysUserDetails) authentication.getPrincipal();
        List<String> roles = sysUserMapper.selectRoleKeysByUserId(userDetails.getId());

        return buildUserInfoVO(userDetails, roles);
    }

    @Override
    public void logout() {
        SecurityContextHolder.clearContext();
    }

    private UserInfoVO buildUserInfoVO(Object userObj, List<String> roles) {
        UserInfoVO vo = new UserInfoVO();
        if (userObj instanceof SysUserDetails userDetails) {
            vo.setId(userDetails.getId());
            vo.setUsername(userDetails.getUsername());
            vo.setNickname(userDetails.getNickname());
            vo.setEmail(userDetails.getEmail());
            vo.setPhone(userDetails.getPhone());
            vo.setAvatar(userDetails.getAvatar());
        } else if (userObj instanceof SysUser user) {
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setEmail(user.getEmail());
            vo.setPhone(user.getPhone());
            vo.setAvatar(user.getAvatar());
        }
        vo.setRoles(roles);
        vo.setPermissions(roles); // 第一阶段权限与角色一致
        return vo;
    }
}
