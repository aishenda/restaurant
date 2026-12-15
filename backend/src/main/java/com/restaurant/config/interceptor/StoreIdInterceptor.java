package com.restaurant.config.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 门店ID解析拦截器（所有请求生效，包括公开接口）
 */
@Component
public class StoreIdInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String storeIdStr = request.getHeader("store-id");
        if (storeIdStr != null && !storeIdStr.isEmpty()) {
            try {
                StoreContext.setStoreId(Long.parseLong(storeIdStr));
            } catch (NumberFormatException ignored) {}
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        StoreContext.clear();
    }
}
