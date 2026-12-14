package com.restaurant.controller;

import com.restaurant.common.Result;
import com.restaurant.service.BannerService;
import com.restaurant.vo.BannerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 轮播图接口（公开）
 */
@RestController
@RequestMapping("/banner")
@RequiredArgsConstructor
public class BannerController {

    private final BannerService bannerService;

    @GetMapping("/list")
    public Result<List<BannerVO>> list() {
        return Result.success(bannerService.list());
    }
}
