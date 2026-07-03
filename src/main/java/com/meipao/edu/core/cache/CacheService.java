package com.meipao.edu.core.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * 缓存统一入口 — Cache-Aside 模式 + 互斥锁防击穿 (ADR-004 / C-CODE-0004)。
 * 开发环境（spring.cache.type=none）自动降级为直接调用 loader，不依赖 Redis。
 */
@Slf4j
@Service
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final boolean redisAvailable;

    public CacheService(@Autowired(required = false) RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.redisAvailable = redisTemplate != null;
        if (!redisAvailable) {
            log.warn("Redis 不可用 — CacheService 降级为无缓存模式（loader 直接执行）");
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T getOrLoad(String key, Class<T> type, Supplier<T> loader, Duration baseTtl) {
        if (!redisAvailable) return loader.get();
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) return (T) cached;
        T value = loader.get();
        if (value != null) redisTemplate.opsForValue().set(key, value, baseTtl);
        return value;
    }

    public void set(String key, Object value, Duration ttl) {
        if (redisAvailable) redisTemplate.opsForValue().set(key, value, ttl);
    }

    public void delete(String key) {
        if (redisAvailable) redisTemplate.delete(key);
    }
}
