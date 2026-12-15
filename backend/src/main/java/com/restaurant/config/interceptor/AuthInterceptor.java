package com.restaurant.config.interceptor;

import com.restaurant.common.BizException;
import com.restaurant.common.ResultCode;
import com.restaurant.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录鉴权拦截器
 * 规则：Controller 方法或类上存在 @AuthCheck 注解时，强制校验 token
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenUtil tokenUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 解析 store-id 头（所有请求都可以携带）
        String storeIdStr = request.getHeader("store-id");
        if (storeIdStr != null && !storeIdStr.isEmpty()) {
            try {
                StoreContext.setStoreId(Long.parseLong(storeIdStr));
            } catch (NumberFormatException ignored) {}
        }

        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;

        boolean needAuth = handlerMethod.hasMethodAnnotation(AuthCheck.class)
                || handlerMethod.getBeanType().isAnnotationPresent(AuthCheck.class);
        if (!needAuth) {
            return true;
        }

        String token = resolveToken(request);
        Long userId = tokenUtil.getUserIdFromToken(token);
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        UserContext.setUserId(userId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
        StoreContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            token = request.getParameter("token");
        }
        return token;
    }
}
