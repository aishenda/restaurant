package com.restaurant.config.interceptor;

import com.restaurant.common.BizException;
import com.restaurant.common.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 管理后台鉴权拦截器
 * 校验 header 中的 admin-token
 */
@Component
@RequiredArgsConstructor
public class AdminAuthInterceptor implements HandlerInterceptor {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${restaurant.token.expire-seconds:604800}")
    private long expireSeconds;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 预检请求放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader("admin-token");
        if (token == null || token.isEmpty()) {
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "请先登录管理后台");
        }
        Object val = redisTemplate.opsForValue().get("admin:token:" + token);
        if (val == null) {
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "登录已过期，请重新登录");
        }
        // 续期
        redisTemplate.expire("admin:token:" + token, expireSeconds, java.util.concurrent.TimeUnit.SECONDS);
        return true;
    }
}
