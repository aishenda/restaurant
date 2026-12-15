package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.entity.Banner;
import com.restaurant.mapper.BannerMapper;
import com.restaurant.config.interceptor.StoreContext;
import com.restaurant.service.BannerService;
import com.restaurant.vo.BannerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 轮播图服务实现
 */
@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private final BannerMapper bannerMapper;

    @Override
    public List<BannerVO> list() {
        List<Banner> banners = bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1)
                .orderByDesc(Banner::getSort));
        if (banners.isEmpty()) {
            return Collections.emptyList();
        }
        return banners.stream().map(b -> {
            BannerVO vo = new BannerVO();
            vo.setId(b.getId());
            vo.setTitle(b.getTitle());
            vo.setImage(b.getImage());
            vo.setLink(b.getLink());
            return vo;
        }).collect(Collectors.toList());
    }
}
