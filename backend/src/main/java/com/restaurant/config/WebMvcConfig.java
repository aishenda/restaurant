package com.restaurant.config;

import com.restaurant.config.interceptor.AdminAuthInterceptor;
import com.restaurant.config.interceptor.StoreIdInterceptor;
import com.restaurant.config.interceptor.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：跨域 + 拦截器
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final AdminAuthInterceptor adminAuthInterceptor;
    private final StoreIdInterceptor storeIdInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // store-id 解析（所有请求）
        registry.addInterceptor(storeIdInterceptor)
                .addPathPatterns("/**");

        // 用户端鉴权（排除 admin 和公开接口）
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/user/login",
                        "/banner/list",
                        "/category/list",
                        "/dish/**",
                        "/config/**",
                        "/store/**",
                        "/merchant/login",
                        "/admin/**",
                        "/static/**",
                        "/error"
                );

        // 管理后台鉴权（排除登录页和静态资源，仅拦截 API）
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/admin/**", "/store/admin/**")
                .excludePathPatterns("/admin/login", "/admin/index.html", "/admin/js/**", "/admin/css/**", "/admin/*.js", "/admin/*.css");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
