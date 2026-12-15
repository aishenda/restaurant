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
    private final com.restaurant.mapper.StoreMapper storeMapper;

    @Override
    public StoreInfoVO getStoreInfo() {
        StoreInfoVO vo = new StoreInfoVO();

        // 优先从 sys_store 表读（与管理后台一致）
        Long storeId = com.restaurant.config.interceptor.StoreContext.getStoreId();
        if (storeId != null) {
            com.restaurant.entity.Store store = storeMapper.selectById(storeId);
            if (store != null) {
                vo.setStoreName(store.getName());
                vo.setStorePhone(store.getPhone());
                vo.setStoreAddress(store.getAddress());
                vo.setStoreLat(store.getLat() != null ? store.getLat() : 31.230390);
                vo.setStoreLng(store.getLng() != null ? store.getLng() : 121.473700);
                vo.setBusinessHours(store.getBusinessHours());
                vo.setNotice(store.getNotice());
                vo.setTimeSlots(getTimeSlots());
                vo.setMinBookingDays(parseInt(getConfigValue("min_booking_days"), 0));
                vo.setMaxBookingDays(parseInt(getConfigValue("max_booking_days"), 30));
                return vo;
            }
        }

        // 兜底：从 sys_config 读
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
        Long storeId = com.restaurant.config.interceptor.StoreContext.getStoreId();
        SysConfig config = sysConfigMapper.selectOne(
                new LambdaQueryWrapper<SysConfig>()
                        .eq(SysConfig::getConfigKey, key)
                        .eq(storeId != null, SysConfig::getStoreId, storeId));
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
