package com.restaurant.service;

import com.restaurant.vo.DishVO;

import java.util.List;

/**
 * 菜品服务接口
 */
public interface DishService {

    /**
     * 按分类查询菜品列表（含规格）
     */
    List<DishVO> listByCategory(Long categoryId);

    /**
     * 查询推荐菜品
     */
    List<DishVO> listRecommend();

    /**
     * 查询菜品详情
     */
    DishVO getDetail(Long dishId);
}
