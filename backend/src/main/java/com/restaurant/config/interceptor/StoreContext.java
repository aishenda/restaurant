package com.restaurant.config.interceptor;

/**
 * 门店上下文（ThreadLocal 存储当前请求的门店ID）
 */
public class StoreContext {

    private static final ThreadLocal<Long> STORE_ID = new ThreadLocal<>();

    public static void setStoreId(Long storeId) {
        STORE_ID.set(storeId);
    }

    public static Long getStoreId() {
        return STORE_ID.get();
    }

    public static void clear() {
        STORE_ID.remove();
    }
}
