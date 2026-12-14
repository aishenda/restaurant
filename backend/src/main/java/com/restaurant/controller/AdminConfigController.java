package com.restaurant.controller;

import com.restaurant.common.Result;
import com.restaurant.entity.SysConfig;
import com.restaurant.mapper.SysConfigMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * 后台 - 系统配置管理
 */
@RestController
@RequestMapping("/admin/config")
@RequiredArgsConstructor
public class AdminConfigController {

    private final SysConfigMapper sysConfigMapper;

    /**
     * 获取全部配置
     */
    @GetMapping("/list")
    public Result<List<SysConfig>> list() {
        return Result.success(sysConfigMapper.selectList(
                new LambdaQueryWrapper<SysConfig>().orderByAsc(SysConfig::getId)));
    }

    /**
     * 批量保存配置（key-value 形式）
     */
    @PostMapping("/save")
    public Result<Void> save(@RequestBody List<Map<String, String>> configs) {
        for (Map<String, String> item : configs) {
            String key = item.get("configKey");
            String value = item.get("configValue");
            if (key == null || key.isEmpty()) continue;
            SysConfig existing = sysConfigMapper.selectOne(
                    new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, key));
            if (existing != null) {
                existing.setConfigValue(value);
                sysConfigMapper.updateById(existing);
            } else {
                SysConfig c = new SysConfig();
                c.setConfigKey(key);
                c.setConfigValue(value);
                c.setRemark(item.getOrDefault("remark", ""));
                sysConfigMapper.insert(c);
            }
        }
        return Result.success();
    }

    /**
     * 单条保存
     */
    @PostMapping("/save-one")
    public Result<Void> saveOne(@RequestBody SysConfig config) {
        SysConfig existing = sysConfigMapper.selectOne(
                new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, config.getConfigKey()));
        if (existing != null) {
            existing.setConfigValue(config.getConfigValue());
            sysConfigMapper.updateById(existing);
        } else {
            sysConfigMapper.insert(config);
        }
        return Result.success();
    }
}
