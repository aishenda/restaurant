package com.restaurant.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.BizException;
import com.restaurant.common.PageResult;
import com.restaurant.common.ResultCode;
import com.restaurant.dto.AdminLoginDTO;
import com.restaurant.entity.*;
import com.restaurant.mapper.*;
import com.restaurant.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 后台管理服务实现
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminUserMapper adminUserMapper;
    private final DishMapper dishMapper;
    private final DishSpecMapper dishSpecMapper;
    private final CategoryMapper categoryMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ReservationMapper reservationMapper;
    private final BannerMapper bannerMapper;
    private final UserMapper userMapper;
    private final CartItemMapper cartItemMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String ADMIN_TOKEN_KEY = "admin:token:";

    @Value("${restaurant.token.expire-seconds:604800}")
    private long expireSeconds;

    // ==================== 登录 ====================

    @Override
    public String login(AdminLoginDTO dto) {
        AdminUser admin = adminUserMapper.selectOne(
                new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, dto.getUsername()));
        if (admin == null || admin.getStatus() != 1) {
            throw new BizException("账号或密码错误");
        }
        if (!BCrypt.checkpw(dto.getPassword(), admin.getPassword())) {
            throw new BizException("账号或密码错误");
        }
        String token = IdUtil.fastSimpleUUID();
        redisTemplate.opsForValue().set(ADMIN_TOKEN_KEY + token, admin.getId(), expireSeconds, TimeUnit.SECONDS);
        return token;
    }

    @Override
    public void logout(String token) {
        if (token != null) {
            redisTemplate.delete(ADMIN_TOKEN_KEY + token);
        }
    }

    // ==================== 仪表盘 ====================

    @Override
    public Map<String, Object> dashboard() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("dishCount", dishMapper.selectCount(new LambdaQueryWrapper<Dish>().eq(Dish::getStatus, 1)));
        map.put("categoryCount", categoryMapper.selectCount(new LambdaQueryWrapper<Category>().eq(Category::getStatus, 1)));
        map.put("userCount", userMapper.selectCount(null));
        map.put("orderCount", orderMapper.selectCount(null));
        map.put("pendingOrderCount", orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderStatus, 0)));
        map.put("todayOrderCount", orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().ge(Order::getCreateTime, java.time.LocalDate.now().atStartOfDay())));
        map.put("resvCount", reservationMapper.selectCount(null));
        map.put("pendingResvCount", reservationMapper.selectCount(
                new LambdaQueryWrapper<Reservation>().eq(Reservation::getStatus, 0)));

        // 总营收
        List<Order> paidOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getPayStatus, 1));
        java.math.BigDecimal totalRevenue = paidOrders.stream()
                .map(Order::getPayAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        map.put("totalRevenue", totalRevenue);

        return map;
    }

    // ==================== 菜品管理 ====================

    @Override
    public PageResult<Dish> dishPage(String keyword, Long categoryId, Integer status, long page, long pageSize) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<Dish>()
                .like(keyword != null && !keyword.isEmpty(), Dish::getName, keyword)
                .eq(categoryId != null, Dish::getCategoryId, categoryId)
                .eq(status != null, Dish::getStatus, status)
                .orderByDesc(Dish::getSort)
                .orderByDesc(Dish::getId);
        Page<Dish> p = dishMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords());
    }

    @Override
    @Transactional
    public void saveDish(Dish dish) {
        if (dish.getId() == null) {
            dishMapper.insert(dish);
        } else {
            dishMapper.updateById(dish);
        }
    }

    @Override
    @Transactional
    public void deleteDish(Long id) {
        dishMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateDishStatus(Long id, Integer status) {
        Dish dish = new Dish();
        dish.setId(id);
        dish.setStatus(status);
        dishMapper.updateById(dish);
    }

    // ==================== 分类管理 ====================

    @Override
    public List<Category> categoryList() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByDesc(Category::getSort));
    }

    @Override
    @Transactional
    public void saveCategory(Category category) {
        if (category.getId() == null) {
            categoryMapper.insert(category);
        } else {
            categoryMapper.updateById(category);
        }
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        categoryMapper.deleteById(id);
    }

    // ==================== 订单管理 ====================

    @Override
    public PageResult<Order> orderPage(String orderNo, Integer orderStatus, long page, long pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .like(orderNo != null && !orderNo.isEmpty(), Order::getOrderNo, orderNo)
                .eq(orderStatus != null, Order::getOrderStatus, orderStatus)
                .orderByDesc(Order::getCreateTime);
        Page<Order> p = orderMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords());
    }

    @Override
    public Map<String, Object> orderDetail(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("order", order);
        map.put("items", items);
        return map;
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long id, Integer status) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BizException(ResultCode.NOT_FOUND, "订单不存在");
        }
        order.setOrderStatus(status);
        if (status == 3) {
            order.setFinishTime(java.time.LocalDateTime.now());
        }
        orderMapper.updateById(order);
    }

    // ==================== 预约管理 ====================

    @Override
    public PageResult<Reservation> reservationPage(String phone, Integer status, long page, long pageSize) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<Reservation>()
                .like(phone != null && !phone.isEmpty(), Reservation::getPhone, phone)
                .eq(status != null, Reservation::getStatus, status)
                .orderByDesc(Reservation::getCreateTime);
        Page<Reservation> p = reservationMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords());
    }

    @Override
    @Transactional
    public void updateReservationStatus(Long id, Integer status, String reason) {
        Reservation r = reservationMapper.selectById(id);
        if (r == null) {
            throw new BizException(ResultCode.NOT_FOUND, "预约不存在");
        }
        r.setStatus(status);
        if (reason != null) {
            r.setCancelReason(reason);
        }
        reservationMapper.updateById(r);
    }

    // ==================== 轮播管理 ====================

    @Override
    public List<Banner> bannerList() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .orderByDesc(Banner::getSort));
    }

    @Override
    @Transactional
    public void saveBanner(Banner banner) {
        if (banner.getId() == null) {
            bannerMapper.insert(banner);
        } else {
            bannerMapper.updateById(banner);
        }
    }

    @Override
    @Transactional
    public void deleteBanner(Long id) {
        bannerMapper.deleteById(id);
    }

    // ==================== 规格管理 ====================

    @Override
    public List<DishSpec> specList(Long dishId) {
        return dishSpecMapper.selectList(new LambdaQueryWrapper<DishSpec>()
                .eq(DishSpec::getDishId, dishId)
                .orderByDesc(DishSpec::getSort));
    }

    @Override
    @Transactional
    public void saveSpec(DishSpec spec) {
        if (spec.getId() == null) {
            dishSpecMapper.insert(spec);
        } else {
            dishSpecMapper.updateById(spec);
        }
    }

    @Override
    @Transactional
    public void deleteSpec(Long id) {
        dishSpecMapper.deleteById(id);
    }
}
