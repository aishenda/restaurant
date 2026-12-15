package com.restaurant.service;

import com.restaurant.dto.AdminLoginDTO;
import com.restaurant.entity.*;
import com.restaurant.common.PageResult;

import java.util.Map;

/**
 * 后台管理服务
 */
public interface AdminService {

    /** 管理员登录，返回 token */
    java.util.Map<String, Object> login(AdminLoginDTO dto);

    /** 退出 */
    void logout(String token);

    /** 仪表盘统计 */
    Map<String, Object> dashboard();

    // ===== 菜品管理 =====
    PageResult<Dish> dishPage(String keyword, Long categoryId, Integer status, Long storeId, Long merchantIdParam, long page, long pageSize);
    void saveDish(Dish dish);
    void deleteDish(Long id);
    void updateDishStatus(Long id, Integer status);

    // ===== 分类管理 =====
    java.util.List<Category> categoryList();
    void saveCategory(Category category);
    void deleteCategory(Long id);

    // ===== 订单管理 =====
    PageResult<Order> orderPage(String orderNo, Integer orderStatus, Long storeId, Long merchantIdParam, long page, long pageSize);
    Map<String, Object> orderDetail(Long id);
    void updateOrderStatus(Long id, Integer status);

    // ===== 预约管理 =====
    PageResult<Reservation> reservationPage(String phone, Integer status, Long storeId, Long merchantIdParam, long page, long pageSize);
    void updateReservationStatus(Long id, Integer status, String reason);

    // ===== 轮播管理 =====
    java.util.List<Banner> bannerList();
    void saveBanner(Banner banner);
    void deleteBanner(Long id);

    // ===== 规格管理 =====
    java.util.List<DishSpec> specList(Long dishId);
    void saveSpec(DishSpec spec);
    void deleteSpec(Long id);
}
