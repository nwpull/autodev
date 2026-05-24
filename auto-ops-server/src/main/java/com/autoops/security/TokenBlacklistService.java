package com.autoops.security;

import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token 黑名单服务
 * 使用内存存储（生产环境建议使用 Redis）
 */
@Service
public class TokenBlacklistService {

    /**
     * 黑名单 Token 集合
     */
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();

    /**
     * 将 Token 加入黑名单
     */
    public void addToBlacklist(String token) {
        blacklistedTokens.add(token);
    }

    /**
     * 检查 Token 是否在黑名单中
     */
    public boolean isBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }
}
