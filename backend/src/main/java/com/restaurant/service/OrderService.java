package com.restaurant.service;

import com.restaurant.common.PageResult;
import com.restaurant.dto.OrderCreateDTO;
import com.restaurant.vo.OrderVO;

/**
 * 订单服务接口
 */
public interface OrderService {

    /**
     * 创建订单
     */
    OrderVO create(Long userId, OrderCreateDTO dto);

    /**
     * 分页查询订单
     */
    PageResult<OrderVO> page(Long userId, Integer orderStatus, long page, long pageSize);

    /**
     * 订单详情
     */
    OrderVO detail(Long userId, Long orderId);

    /**
     * 取消订单
     */
    void cancel(Long userId, Long orderId, String reason);

    /**
     * 模拟支付（演示用，生产替换为真实微信支付）
     */
    void mockPay(Long userId, Long orderId);
}
