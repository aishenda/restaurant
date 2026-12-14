package com.restaurant.service;

import com.restaurant.dto.CartAddDTO;
import com.restaurant.vo.CartItemVO;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {

    /**
     * 加入购物车
     */
    void add(Long userId, CartAddDTO dto);

    /**
     * 更新数量
     */
    void update(Long userId, Long cartItemId, Integer quantity);

    /**
     * 删除
     */
    void delete(Long userId, Long cartItemId);

    /**
     * 清空
     */
    void clear(Long userId);

    /**
     * 查询当前用户购物车
     */
    List<CartItemVO> list(Long userId);
}
