package com.restaurant.util;

import com.restaurant.common.BizException;
import com.restaurant.common.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 防重复提交（幂等）工具
 * 基于 Redis SETNX 实现：同 key 在过期时间内只允许一次提交
 */
@Component
@RequiredArgsConstructor
public class IdempotentUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${restaurant.idempotent.key-prefix:idem:}")
    private String keyPrefix;

    @Value("${restaurant.idempotent.expire-seconds:60}")
    private long expireSeconds;

    /**
     * 尝试获取提交锁
     *
     * @param bizKey 业务唯一键，如 userId + 接口名
     */
    public void tryLock(String bizKey) {
        String key = keyPrefix + bizKey;
        Boolean ok = redisTemplate.opsForValue().setIfAbsent(key, "1", expireSeconds, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(ok)) {
            throw new BizException(ResultCode.DUPLICATE_SUBMIT);
        }
    }

    /**
     * 释放锁（提交失败时调用）
     */
    public void release(String bizKey) {
        redisTemplate.delete(keyPrefix + bizKey);
    }
}
