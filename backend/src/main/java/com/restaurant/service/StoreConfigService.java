package com.restaurant.service;

import com.restaurant.vo.StoreInfoVO;

import java.util.List;

/**
 * 门店配置服务接口
 */
public interface StoreConfigService {

    /**
     * 获取门店信息
     */
    StoreInfoVO getStoreInfo();

    /**
     * 根据 key 获取配置值
     */
    String getConfigValue(String key);

    /**
     * 获取可预约时间段列表
     */
    List<String> getTimeSlots();
}
