package com.restaurant.service;

import com.restaurant.common.PageResult;
import com.restaurant.dto.ReservationCreateDTO;
import com.restaurant.vo.ReservationVO;

/**
 * 预约服务接口
 */
public interface ReservationService {

    /**
     * 创建预约
     */
    ReservationVO create(Long userId, ReservationCreateDTO dto);

    /**
     * 分页查询当前用户预约
     */
    PageResult<ReservationVO> page(Long userId, Integer status, long page, long pageSize);

    /**
     * 预约详情
     */
    ReservationVO detail(Long userId, Long reservationId);

    /**
     * 取消预约
     */
    void cancel(Long userId, Long reservationId, String reason);
}
