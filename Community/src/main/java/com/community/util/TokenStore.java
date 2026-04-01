package com.community.util;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存 Token 存储器（替代 Redis）
 */
@Component
public class TokenStore {
    
    // 使用 ConcurrentHashMap 存储 token
    private final Map<String, Object> tokenStorage = new ConcurrentHashMap<>();
    
    /**
     * 存储 token
     */
    public void set(String key, Object value, long expireTime) {
        tokenStorage.put(key, value);
        
        // 设置过期时间（这里简化处理，实际应该用定时任务清理）
        // 由于是内存存储，token 会在服务重启后失效
    }
    
    /**
     * 获取 token
     */
    public Object get(String key) {
        return tokenStorage.get(key);
    }
    
    /**
     * 删除 token
     */
    public void delete(String key) {
        tokenStorage.remove(key);
    }
    
    /**
     * 检查 token 是否存在
     */
    public boolean hasKey(String key) {
        return tokenStorage.containsKey(key);
    }
    
    /**
     * 清理过期的 token（简化版本）
     */
    public void cleanup() {
        // 这里可以添加定时任务清理逻辑
        // 目前简化处理，不自动清理
    }
}
