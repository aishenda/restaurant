package com.restaurant.controller;

import com.restaurant.common.Result;
import com.restaurant.config.interceptor.AuthCheck;
import com.restaurant.config.interceptor.UserContext;
import com.restaurant.dto.CartAddDTO;
import com.restaurant.dto.CartUpdateDTO;
import com.restaurant.service.CartService;
import com.restaurant.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 购物车接口（需登录）
 */
@RestController
@RequestMapping("/cart")
@AuthCheck
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 加入购物车
     */
    @PostMapping("/add")
    public Result<Void> add(@Valid @RequestBody CartAddDTO dto) {
        cartService.add(UserContext.requireUserId(), dto);
        return Result.success();
    }

    /**
     * 更新数量（quantity=0 删除）
     */
    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody CartUpdateDTO dto) {
        cartService.update(UserContext.requireUserId(), dto.getId(), dto.getQuantity());
        return Result.success();
    }

    /**
     * 删除单项
     */
    @DeleteMapping("/delete")
    public Result<Void> delete(@RequestParam Long id) {
        cartService.delete(UserContext.requireUserId(), id);
        return Result.success();
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public Result<Void> clear() {
        cartService.clear(UserContext.requireUserId());
        return Result.success();
    }

    /**
     * 购物车列表
     */
    @GetMapping("/list")
    public Result<List<CartItemVO>> list() {
        return Result.success(cartService.list(UserContext.requireUserId()));
    }
}
