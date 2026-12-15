package com.restaurant.util;

import cn.hutool.core.util.IdUtil;
import com.restaurant.common.BizException;
import com.restaurant.common.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Token 工具：生成 / 校验 / 注销
 * 实现：随机 UUID 作为 token，Redis 存储 token -> userId 映射
 */
@Component
@RequiredArgsConstructor
public class TokenUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String TOKEN_KEY_PREFIX = "auth:token:";

    @Value("${restaurant.token.expire-seconds:604800}")
    private long expireSeconds;

    /**
     * 为用户生成 token 并写入 Redis
     */
    public String createToken(Long userId) {
        String token = IdUtil.fastSimpleUUID();
        redisTemplate.opsForValue().set(TOKEN_KEY_PREFIX + token, userId, expireSeconds, TimeUnit.SECONDS);
        return token;
    }

    /**
     * 根据 token 获取 userId，无效返回 null
     */
    public Long getUserIdFromToken(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        Object val = redisTemplate.opsForValue().get(TOKEN_KEY_PREFIX + token);
        return val == null ? null : Long.valueOf(val.toString());
    }

    /**
     * 校验 token 并返回 userId，无效抛异常
     */
    public Long requireUserId(String token) {
        Long userId = getUserIdFromToken(token);
        if (userId == null) {
            throw new BizException(ResultCode.TOKEN_INVALID);
        }
        // 续期
        redisTemplate.expire(TOKEN_KEY_PREFIX + token, expireSeconds, TimeUnit.SECONDS);
        return userId;
    }

    /**
     * 注销 token
     */
    public void removeToken(String token) {
        if (token != null && !token.isEmpty()) {
            redisTemplate.delete(TOKEN_KEY_PREFIX + token);
        }
    }

    // ==================== 商户 Token ====================

    private static final String MERCHANT_TOKEN_KEY = "merchant:token:";

    public String createMerchantToken(Long merchantId) {
        String token = IdUtil.fastSimpleUUID();
        redisTemplate.opsForValue().set(MERCHANT_TOKEN_KEY + token, merchantId, expireSeconds, TimeUnit.SECONDS);
        return token;
    }

    public Long getMerchantIdFromToken(String token) {
        if (token == null || token.isEmpty()) return null;
        Object val = redisTemplate.opsForValue().get(MERCHANT_TOKEN_KEY + token);
        return val == null ? null : Long.valueOf(val.toString());
    }

    public Long requireMerchantId(String token) {
        Long merchantId = getMerchantIdFromToken(token);
        if (merchantId == null) {
            throw new BizException(ResultCode.TOKEN_INVALID);
        }
        redisTemplate.expire(MERCHANT_TOKEN_KEY + token, expireSeconds, TimeUnit.SECONDS);
        return merchantId;
    }

    public void removeMerchantToken(String token) {
        if (token != null && !token.isEmpty()) {
            redisTemplate.delete(MERCHANT_TOKEN_KEY + token);
        }
    }
}
