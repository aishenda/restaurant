package com.restaurant.controller;

import com.restaurant.common.PageResult;
import com.restaurant.common.Result;
import com.restaurant.dto.AdminLoginDTO;
import com.restaurant.entity.*;
import com.restaurant.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 后台管理接口
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ==================== 登录 ====================

    @PostMapping("/login")
    public Result<java.util.Map<String, Object>> login(@Valid @RequestBody AdminLoginDTO dto) {
        return Result.success(adminService.login(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "admin-token", required = false) String token) {
        adminService.logout(token);
        return Result.success();
    }

    // ==================== 仪表盘 ====================

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(adminService.dashboard());
    }

    // ==================== 菜品 ====================

    @GetMapping("/dish/page")
    public Result<PageResult<Dish>> dishPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(adminService.dishPage(keyword, categoryId, status, storeId, merchantId, page, pageSize));
    }

    @PostMapping("/dish/save")
    public Result<Void> saveDish(@RequestBody Dish dish) {
        adminService.saveDish(dish);
        return Result.success();
    }

    @DeleteMapping("/dish/delete")
    public Result<Void> deleteDish(@RequestParam Long id) {
        adminService.deleteDish(id);
        return Result.success();
    }

    @PutMapping("/dish/status")
    public Result<Void> updateDishStatus(@RequestParam Long id, @RequestParam Integer status) {
        adminService.updateDishStatus(id, status);
        return Result.success();
    }

    // ==================== 规格 ====================

    @GetMapping("/dish/specs")
    public Result<List<DishSpec>> specList(@RequestParam Long dishId) {
        return Result.success(adminService.specList(dishId));
    }

    @PostMapping("/dish/spec/save")
    public Result<Void> saveSpec(@RequestBody DishSpec spec) {
        adminService.saveSpec(spec);
        return Result.success();
    }

    @DeleteMapping("/dish/spec/delete")
    public Result<Void> deleteSpec(@RequestParam Long id) {
        adminService.deleteSpec(id);
        return Result.success();
    }

    // ==================== 分类 ====================

    @GetMapping("/category/list")
    public Result<List<Category>> categoryList() {
        return Result.success(adminService.categoryList());
    }

    @PostMapping("/category/save")
    public Result<Void> saveCategory(@RequestBody Category category) {
        adminService.saveCategory(category);
        return Result.success();
    }

    @DeleteMapping("/category/delete")
    public Result<Void> deleteCategory(@RequestParam Long id) {
        adminService.deleteCategory(id);
        return Result.success();
    }

    // ==================== 订单 ====================

    @GetMapping("/order/page")
    public Result<PageResult<Order>> orderPage(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(adminService.orderPage(orderNo, orderStatus, storeId, merchantId, page, pageSize));
    }

    @GetMapping("/order/detail")
    public Result<Map<String, Object>> orderDetail(@RequestParam Long id) {
        return Result.success(adminService.orderDetail(id));
    }

    @PutMapping("/order/status")
    public Result<Void> updateOrderStatus(@RequestParam Long id, @RequestParam Integer status) {
        adminService.updateOrderStatus(id, status);
        return Result.success();
    }

    // ==================== 预约 ====================

    @GetMapping("/reservation/page")
    public Result<PageResult<Reservation>> reservationPage(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(adminService.reservationPage(phone, status, storeId, merchantId, page, pageSize));
    }

    @PutMapping("/reservation/status")
    public Result<Void> updateReservationStatus(
            @RequestParam Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String reason) {
        adminService.updateReservationStatus(id, status, reason);
        return Result.success();
    }

    // ==================== 轮播 ====================

    @GetMapping("/banner/list")
    public Result<List<Banner>> bannerList() {
        return Result.success(adminService.bannerList());
    }

    @PostMapping("/banner/save")
    public Result<Void> saveBanner(@RequestBody Banner banner) {
        adminService.saveBanner(banner);
        return Result.success();
    }

    @DeleteMapping("/banner/delete")
    public Result<Void> deleteBanner(@RequestParam Long id) {
        adminService.deleteBanner(id);
        return Result.success();
    }
}
