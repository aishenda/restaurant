package com.restaurant.controller;

import com.restaurant.common.PageResult;
import com.restaurant.common.Result;
import com.restaurant.config.interceptor.AuthCheck;
import com.restaurant.config.interceptor.UserContext;
import com.restaurant.dto.OrderCreateDTO;
import com.restaurant.service.OrderService;
import com.restaurant.util.IdempotentUtil;
import com.restaurant.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 订单接口（需登录）
 */
@RestController
@RequestMapping("/order")
@AuthCheck
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final IdempotentUtil idempotentUtil;

    /**
     * 创建订单（防重复提交）
     */
    @PostMapping("/create")
    public Result<OrderVO> create(@Valid @RequestBody OrderCreateDTO dto) {
        Long userId = UserContext.requireUserId();
        String idemKey = "order:" + userId;
        idempotentUtil.tryLock(idemKey);
        try {
            return Result.success(orderService.create(userId, dto));
        } catch (Exception e) {
            idempotentUtil.release(idemKey);
            throw e;
        }
    }

    /**
     * 订单列表
     */
    @GetMapping("/page")
    public Result<PageResult<OrderVO>> page(
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(orderService.page(UserContext.requireUserId(), orderStatus, page, pageSize));
    }

    /**
     * 订单详情
     */
    @GetMapping("/detail")
    public Result<OrderVO> detail(@RequestParam Long id) {
        return Result.success(orderService.detail(UserContext.requireUserId(), id));
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel")
    public Result<Void> cancel(@RequestParam Long id,
                               @RequestParam(required = false) String reason) {
        orderService.cancel(UserContext.requireUserId(), id, reason);
        return Result.success();
    }

    /**
     * 模拟支付（演示用，生产环境替换为微信支付统一下单）
     */
    @PostMapping("/pay")
    public Result<Void> pay(@RequestParam Long id) {
        orderService.mockPay(UserContext.requireUserId(), id);
        return Result.success();
    }
}
