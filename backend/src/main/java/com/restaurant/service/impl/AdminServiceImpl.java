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
import com.restaurant.entity.Staff;
import com.restaurant.config.interceptor.AdminContext;
import com.restaurant.entity.Merchant;
import com.restaurant.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.concurrent.TimeUnit;

/**
 * 后台管理服务实现
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminUserMapper adminUserMapper;
    private final MerchantMapper merchantMapper;
    private final StaffMapper staffMapper;
    private final RoleMapper roleMapper;
    private final DishMapper dishMapper;
    private final DishSpecMapper dishSpecMapper;
    private final CategoryMapper categoryMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ReservationMapper reservationMapper;
    private final BannerMapper bannerMapper;
    private final UserMapper userMapper;
    private final CartItemMapper cartItemMapper;
    private final com.restaurant.mapper.StoreMapper storeMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String ADMIN_TOKEN_KEY = "admin:token:";

    @Value("${restaurant.token.expire-seconds:604800}")
    private long expireSeconds;

    // ==================== 登录 ====================

    @Override
    public java.util.Map<String, Object> login(AdminLoginDTO dto) {
        // 先查超管
        AdminUser admin = adminUserMapper.selectOne(
                new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, dto.getUsername()));
        if (admin != null && admin.getStatus() == 1 && BCrypt.checkpw(dto.getPassword(), admin.getPassword())) {
            String token = IdUtil.fastSimpleUUID();
            // 存储: "adminId:role:merchantId"
            String session = admin.getId() + ":admin:0";
            redisTemplate.opsForValue().set(ADMIN_TOKEN_KEY + token, session, expireSeconds, TimeUnit.SECONDS);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("token", token);
            result.put("role", "admin");
            result.put("name", admin.getRealName());
            return result;
        }

        // 再查商户
        Merchant merchant = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getUsername, dto.getUsername()));
        if (merchant != null && merchant.getStatus() == 1 && BCrypt.checkpw(dto.getPassword(), merchant.getPassword())) {
            String token = IdUtil.fastSimpleUUID();
            // 存储: "adminId:role:merchantId"
            String session = merchant.getId() + ":merchant:" + merchant.getId();
            redisTemplate.opsForValue().set(ADMIN_TOKEN_KEY + token, session, expireSeconds, TimeUnit.SECONDS);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("token", token);
            result.put("role", "merchant");
            result.put("merchantId", merchant.getId());
            result.put("name", merchant.getName());
            return result;
        }

        // 再查门店员工（店长/收银员）
        Staff staff = staffMapper.selectOne(
                new LambdaQueryWrapper<Staff>().eq(Staff::getUsername, dto.getUsername()));
        if (staff != null && staff.getStatus() == 1 && BCrypt.checkpw(dto.getPassword(), staff.getPassword())) {
            String token = IdUtil.fastSimpleUUID();
            // 从商户角色表获取权限
            String permissions = "[]";
            String roleName = staff.getRole();
            if (staff.getRoleId() != null && staff.getRoleId() > 0) {
                Role role = roleMapper.selectById(staff.getRoleId());
                if (role != null) {
                    permissions = role.getPermissions() != null ? role.getPermissions() : "[]";
                    roleName = role.getRoleName();
                }
            }
            // 格式: "adminId:role:merchantId:storeId"
            String session = staff.getId() + ":" + staff.getRole() + ":" + staff.getMerchantId() + ":" + staff.getStoreId();
            redisTemplate.opsForValue().set(ADMIN_TOKEN_KEY + token, session, expireSeconds, TimeUnit.SECONDS);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("token", token);
            result.put("role", staff.getRole());
            result.put("roleName", roleName);
            result.put("merchantId", staff.getMerchantId());
            result.put("storeId", staff.getStoreId());
            result.put("name", staff.getRealName());
            result.put("permissions", permissions);
            return result;
        }

        throw new BizException("账号或密码错误");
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
        Long merchantId = AdminContext.getMerchantId();
        List<Long> storeIds = getStoreIds(merchantId);
        boolean filtered = merchantId != null || AdminContext.getStoreId() != null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("dishCount", dishMapper.selectCount(new LambdaQueryWrapper<Dish>().eq(Dish::getStatus, 1)
                .in(filtered, Dish::getStoreId, storeIds)));
        map.put("categoryCount", categoryMapper.selectCount(new LambdaQueryWrapper<Category>().eq(Category::getStatus, 1)
                .in(filtered, Category::getStoreId, storeIds)));
        map.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<User>()
                .in(filtered, User::getStoreId, storeIds)));
        map.put("merchantCount", merchantMapper.selectCount(null));
        map.put("orderCount", orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .in(filtered, Order::getStoreId, storeIds)));
        map.put("pendingOrderCount", orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderStatus, 0)
                .in(filtered, Order::getStoreId, storeIds)));
        map.put("todayOrderCount", orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().ge(Order::getCreateTime, java.time.LocalDate.now().atStartOfDay())
                .in(filtered, Order::getStoreId, storeIds)));
        map.put("resvCount", reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>()
                .in(filtered, Reservation::getStoreId, storeIds)));
        map.put("pendingResvCount", reservationMapper.selectCount(
                new LambdaQueryWrapper<Reservation>().eq(Reservation::getStatus, 0)
                .in(filtered, Reservation::getStoreId, storeIds)));

        // 总营收
        List<Order> paidOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getPayStatus, 1)
                .in(filtered, Order::getStoreId, storeIds));
        java.math.BigDecimal totalRevenue = paidOrders.stream()
                .map(Order::getPayAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        map.put("totalRevenue", totalRevenue);

        return map;
    }

    // ==================== 菜品管理 ====================

    @Override
    public PageResult<Dish> dishPage(String keyword, Long categoryId, Integer status, Long storeId, Long merchantIdParam, long page, long pageSize) {
        Long merchantId = merchantIdParam != null ? merchantIdParam : AdminContext.getMerchantId();
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<Dish>()
                .like(keyword != null && !keyword.isEmpty(), Dish::getName, keyword)
                .eq(categoryId != null, Dish::getCategoryId, categoryId)
                .eq(status != null, Dish::getStatus, status)
                .in(merchantId != null, Dish::getStoreId, getStoreIds(merchantId))
                .eq(storeId != null, Dish::getStoreId, storeId)
                .orderByDesc(Dish::getSort)
                .orderByDesc(Dish::getId);
        Page<Dish> p = dishMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords());
    }

    @Override
    @Transactional
    public void saveDish(Dish dish) {
        if (dish.getId() == null) {
            Long staffStoreId = AdminContext.getStoreId();
            if (staffStoreId != null) dish.setStoreId(staffStoreId);
            if (dish.getStoreId() == null) dish.setStoreId(0L);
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
        Long merchantId = AdminContext.getMerchantId();
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .in(merchantId != null, Category::getStoreId, getStoreIds(merchantId))
                .orderByDesc(Category::getSort));
    }

    @Override
    @Transactional
    public void saveCategory(Category category) {
        if (category.getId() == null) {
            Long staffStoreId = AdminContext.getStoreId();
            if (staffStoreId != null) category.setStoreId(staffStoreId);
            if (category.getStoreId() == null) category.setStoreId(0L);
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
    public PageResult<Order> orderPage(String orderNo, Integer orderStatus, Long storeId, Long merchantIdParam, long page, long pageSize) {
        Long merchantId = merchantIdParam != null ? merchantIdParam : AdminContext.getMerchantId();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .like(orderNo != null && !orderNo.isEmpty(), Order::getOrderNo, orderNo)
                .eq(orderStatus != null, Order::getOrderStatus, orderStatus)
                .in(merchantId != null, Order::getStoreId, getStoreIds(merchantId))
                .eq(storeId != null, Order::getStoreId, storeId)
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
    public PageResult<Reservation> reservationPage(String phone, Integer status, Long storeId, Long merchantIdParam, long page, long pageSize) {
        Long merchantId = merchantIdParam != null ? merchantIdParam : AdminContext.getMerchantId();
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<Reservation>()
                .like(phone != null && !phone.isEmpty(), Reservation::getPhone, phone)
                .eq(status != null, Reservation::getStatus, status)
                .in(merchantId != null, Reservation::getStoreId, getStoreIds(merchantId))
                .eq(storeId != null, Reservation::getStoreId, storeId)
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
        Long merchantId = AdminContext.getMerchantId();
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .in(merchantId != null, Banner::getStoreId, getStoreIds(merchantId))
                .orderByDesc(Banner::getSort));
    }

    @Override
    @Transactional
    public void saveBanner(Banner banner) {
        if (banner.getId() == null) {
            Long staffStoreId = AdminContext.getStoreId();
            if (staffStoreId != null) banner.setStoreId(staffStoreId);
            if (banner.getStoreId() == null) banner.setStoreId(0L);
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

    /** 获取商户下的门店ID列表 */
    private List<Long> getStoreIds(Long merchantId) {
        if (merchantId == null) return null;
        List<Long> ids = storeMapper.selectList(new LambdaQueryWrapper<com.restaurant.entity.Store>()
                        .eq(com.restaurant.entity.Store::getMerchantId, merchantId))
                .stream().map(com.restaurant.entity.Store::getId).collect(Collectors.toList());
        // 空列表会导致 IN () 无效 SQL，用 -1 兜底
        return ids.isEmpty() ? Collections.singletonList(-1L) : ids;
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
