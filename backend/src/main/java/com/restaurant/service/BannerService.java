package com.restaurant.service;

import com.restaurant.vo.BannerVO;

import java.util.List;

/**
 * 轮播图服务接口
 */
public interface BannerService {

    /**
     * 查询上架中的轮播图
     */
    List<BannerVO> list();
}
