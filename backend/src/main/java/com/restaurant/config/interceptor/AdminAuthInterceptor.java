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
 * 解析 admin-token -> AdminContext (adminId / role / merchantId)
 */
@Component
@RequiredArgsConstructor
public class AdminAuthInterceptor implements HandlerInterceptor {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${restaurant.token.expire-seconds:604800}")
    private long expireSeconds;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader("admin-token");
        if (token == null || token.isEmpty()) {
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "请先登录后台");
        }
        Object val = redisTemplate.opsForValue().get("admin:token:" + token);
        if (val == null) {
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), "登录已过期，请重新登录");
        }

        String session = val.toString();
        String[] parts = session.split(":");
        if (parts.length >= 4) {
            // 员工: adminId:role:merchantId:storeId
            AdminContext.setAdminId(Long.parseLong(parts[0]));
            AdminContext.setRole(parts[1]);
            long merchantId = Long.parseLong(parts[2]);
            long storeId = Long.parseLong(parts[3]);
            if (merchantId > 0) AdminContext.setMerchantId(merchantId);
            if (storeId > 0) AdminContext.setStoreId(storeId);
        } else if (parts.length >= 3) {
            // 超管/商户: adminId:role:merchantId
            AdminContext.setAdminId(Long.parseLong(parts[0]));
            AdminContext.setRole(parts[1]);
            long merchantId = Long.parseLong(parts[2]);
            if (merchantId > 0) AdminContext.setMerchantId(merchantId);
        } else {
            AdminContext.setAdminId(Long.parseLong(session));
            AdminContext.setRole("admin");
        }

        redisTemplate.expire("admin:token:" + token, expireSeconds, java.util.concurrent.TimeUnit.SECONDS);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        AdminContext.clear();
    }
}
