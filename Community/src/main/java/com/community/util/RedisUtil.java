package com.community.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis 工具类（现在使用内存存储，替代 Redis）
 */
@Component
public class RedisUtil {

    @Autowired
    private TokenStore tokenStore;

    /**
     * 设置缓存
     */
    public void set(String key, Object value) {
        tokenStore.set(key, value, 0);
    }

    /**
     * 设置缓存（带过期时间，单位：秒）
     */
    public void set(String key, Object value, long timeout) {
        tokenStore.set(key, value, timeout);
    }

    /**
     * 获取缓存
     */
    public Object get(String key) {
        return tokenStore.get(key);
    }

    /**
     * 删除缓存
     */
    public void delete(String key) {
        tokenStore.delete(key);
    }

    /**
     * 判断 key 是否存在
     */
    public boolean hasKey(String key) {
        return tokenStore.hasKey(key);
    }

    /**
     * 设置过期时间（单位：秒）
     */
    public void expire(String key, long timeout) {
        // 内存存储不支持动态过期，忽略
    }

}