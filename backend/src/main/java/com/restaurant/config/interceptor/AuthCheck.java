package com.restaurant.config.interceptor;

import java.lang.annotation.*;

/**
 * 标注在 Controller 方法/类上表示需要登录鉴权
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuthCheck {
}
