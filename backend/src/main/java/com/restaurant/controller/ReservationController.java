package com.restaurant.controller;

import com.restaurant.common.PageResult;
import com.restaurant.common.Result;
import com.restaurant.config.interceptor.AuthCheck;
import com.restaurant.config.interceptor.UserContext;
import com.restaurant.dto.ReservationCreateDTO;
import com.restaurant.service.ReservationService;
import com.restaurant.util.IdempotentUtil;
import com.restaurant.vo.ReservationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 预约接口（需登录）
 */
@RestController
@RequestMapping("/reservation")
@AuthCheck
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final IdempotentUtil idempotentUtil;

    /**
     * 创建预约（防重复提交）
     */
    @PostMapping("/create")
    public Result<ReservationVO> create(@Valid @RequestBody ReservationCreateDTO dto) {
        Long userId = UserContext.requireUserId();
        String idemKey = "resv:" + userId;
        idempotentUtil.tryLock(idemKey);
        try {
            return Result.success(reservationService.create(userId, dto));
        } catch (Exception e) {
            idempotentUtil.release(idemKey);
            throw e;
        }
    }

    /**
     * 我的预约列表
     */
    @GetMapping("/page")
    public Result<PageResult<ReservationVO>> page(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(reservationService.page(UserContext.requireUserId(), status, page, pageSize));
    }

    /**
     * 预约详情
     */
    @GetMapping("/detail")
    public Result<ReservationVO> detail(@RequestParam Long id) {
        return Result.success(reservationService.detail(UserContext.requireUserId(), id));
    }

    /**
     * 取消预约
     */
    @PostMapping("/cancel")
    public Result<Void> cancel(@RequestParam Long id,
                               @RequestParam(required = false) String reason) {
        reservationService.cancel(UserContext.requireUserId(), id, reason);
        return Result.success();
    }
}
