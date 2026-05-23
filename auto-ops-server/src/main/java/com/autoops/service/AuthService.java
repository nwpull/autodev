package com.autoops.service;

import com.autoops.dto.LoginRequest;
import com.autoops.dto.RegisterRequest;
import com.autoops.vo.LoginVO;
import com.autoops.vo.UserInfoVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     */
    LoginVO login(LoginRequest request);

    /**
     * 用户注册
     */
    void register(RegisterRequest request);

    /**
     * 获取当前登录用户信息
     */
    UserInfoVO getCurrentUserInfo();

    /**
     * 退出登录
     */
    void logout();
}
