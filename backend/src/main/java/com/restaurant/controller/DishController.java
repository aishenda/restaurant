package com.restaurant.controller;

import com.restaurant.common.Result;
import com.restaurant.service.DishService;
import com.restaurant.vo.DishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品接口（公开）
 */
@RestController
@RequestMapping("/dish")
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;

    /**
     * 按分类查询菜品
     */
    @GetMapping("/list")
    public Result<List<DishVO>> list(@RequestParam(required = false) Long categoryId) {
        return Result.success(dishService.listByCategory(categoryId));
    }

    /**
     * 推荐菜品
     */
    @GetMapping("/recommend")
    public Result<List<DishVO>> recommend() {
        return Result.success(dishService.listRecommend());
    }

    /**
     * 菜品详情
     */
    @GetMapping("/detail")
    public Result<DishVO> detail(@RequestParam Long id) {
        return Result.success(dishService.getDetail(id));
    }
}
