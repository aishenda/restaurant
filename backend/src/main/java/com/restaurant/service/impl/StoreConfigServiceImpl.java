package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.entity.SysConfig;
import com.restaurant.mapper.SysConfigMapper;
import com.restaurant.service.StoreConfigService;
import com.restaurant.vo.StoreInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 门店配置服务实现
 */
@Service
@RequiredArgsConstructor
public class StoreConfigServiceImpl implements StoreConfigService {

    private final SysConfigMapper sysConfigMapper;

    @Override
    public StoreInfoVO getStoreInfo() {
        StoreInfoVO vo = new StoreInfoVO();
        vo.setStoreName(getConfigValue("store_name"));
        vo.setStorePhone(getConfigValue("store_phone"));
        vo.setStoreAddress(getConfigValue("store_address"));
        vo.setStoreLat(parseDouble(getConfigValue("store_lat"), 31.230390));
        vo.setStoreLng(parseDouble(getConfigValue("store_lng"), 121.473700));
        vo.setBusinessHours(getConfigValue("business_hours"));
        vo.setNotice(getConfigValue("notice"));
        vo.setTimeSlots(getTimeSlots());
        vo.setMinBookingDays(parseInt(getConfigValue("min_booking_days"), 0));
        vo.setMaxBookingDays(parseInt(getConfigValue("max_booking_days"), 30));
        return vo;
    }

    private double parseDouble(String val, double def) {
        try {
            return val == null || val.isEmpty() ? def : Double.parseDouble(val.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    @Override
    public String getConfigValue(String key) {
        SysConfig config = sysConfigMapper.selectOne(
                new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, key));
        return config != null ? config.getConfigValue() : "";
    }

    @Override
    public List<String> getTimeSlots() {
        String raw = getConfigValue("time_slots");
        if (raw == null || raw.isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private int parseInt(String val, int def) {
        try {
            return val == null ? def : Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
