package com.restaurant.config.interceptor;

/**
 * 管理后台请求上下文（超管/商户/店长/收银员）
 */
public class AdminContext {

    private static final ThreadLocal<Long> ADMIN_ID = new ThreadLocal<>();
    private static final ThreadLocal<Long> MERCHANT_ID = new ThreadLocal<>();
    private static final ThreadLocal<Long> STORE_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    public static void setAdminId(Long id) { ADMIN_ID.set(id); }
    public static Long getAdminId() { return ADMIN_ID.get(); }

    public static void setMerchantId(Long id) { MERCHANT_ID.set(id); }
    public static Long getMerchantId() { return MERCHANT_ID.get(); }

    public static void setStoreId(Long id) { STORE_ID.set(id); }
    /** 员工限定门店，超管/商户返回 null */
    public static Long getStoreId() { return STORE_ID.get(); }

    public static void setRole(String role) { ROLE.set(role); }
    public static String getRole() { return ROLE.get(); }

    public static boolean isAdmin() { return "admin".equals(ROLE.get()); }
    public static boolean isMerchant() { return "merchant".equals(ROLE.get()); }
    public static boolean isStoreManager() { return "store_manager".equals(ROLE.get()); }
    public static boolean isCashier() { return "cashier".equals(ROLE.get()); }
    /** 是否为门店级员工（店长/收银员） */
    public static boolean isStaff() { return isStoreManager() || isCashier(); }

    public static void clear() {
        ADMIN_ID.remove();
        MERCHANT_ID.remove();
        STORE_ID.remove();
        ROLE.remove();
    }
}
