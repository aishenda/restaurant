package com.restaurant.controller;

import com.restaurant.common.Result;
import com.restaurant.service.StoreConfigService;
import com.restaurant.vo.StoreInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 门店配置接口（公开）
 */
@RestController
@RequestMapping("/config")
@RequiredArgsConstructor
public class ConfigController {

    private final StoreConfigService storeConfigService;

    /**
     * 获取门店信息
     */
    @GetMapping("/store")
    public Result<StoreInfoVO> storeInfo() {
        return Result.success(storeConfigService.getStoreInfo());
    }
}
