package com.autoops.security;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * JWT Token 提供者
 */
@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${security.jwt.key}")
    private String secretKey;

    @Value("${security.jwt.ttl}")
    private Long ttl;

    /**
     * 生成 JWT Token
     *
     * @param username   用户名
     * @param roles      角色列表
     * @return JWT Token
     */
    public String generateToken(String username, List<String> roles) {
        Map<String, Object> payload = new HashMap<>();
        payload.put(JWTPayload.SUBJECT, username);
        payload.put("roles", roles);
        payload.put(JWTPayload.ISSUED_AT, new Date());
        payload.put(JWTPayload.EXPIRES_AT, new Date(System.currentTimeMillis() + ttl * 1000));

        return JWTUtil.createToken(payload, secretKey.getBytes());
    }

    /**
     * 验证 Token 是否有效
     */
    public boolean validateToken(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            return jwt.setKey(secretKey.getBytes()).validate(0);
        } catch (Exception e) {
            log.debug("Token验证失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 从 Token 中获取用户名
     */
    public String getUsername(String token) {
        JWT jwt = JWTUtil.parseToken(token);
        return (String) jwt.getPayload(JWTPayload.SUBJECT);
    }

    /**
     * 从 Token 中获取角色列表
     */
    @SuppressWarnings("unchecked")
    public List<String> getRoles(String token) {
        JWT jwt = JWTUtil.parseToken(token);
        Object roles = jwt.getPayload("roles");
        if (roles instanceof List) {
            return (List<String>) roles;
        }
        return Collections.emptyList();
    }
}
