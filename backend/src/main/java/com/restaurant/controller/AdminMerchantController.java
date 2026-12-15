package com.restaurant.controller;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.PageResult;
import com.restaurant.common.Result;
import com.restaurant.entity.Merchant;
import com.restaurant.mapper.MerchantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 后台 - 商户管理
 */
@RestController
@RequestMapping("/admin/merchant")
@RequiredArgsConstructor
public class AdminMerchantController {

    private final MerchantMapper merchantMapper;

    @GetMapping("/list")
    public Result<List<Merchant>> list() {
        return Result.success(merchantMapper.selectList(
                new LambdaQueryWrapper<Merchant>().orderByDesc(Merchant::getId)));
    }

    @GetMapping("/page")
    public Result<PageResult<Merchant>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize) {
        LambdaQueryWrapper<Merchant> w = new LambdaQueryWrapper<Merchant>()
                .like(keyword != null && !keyword.isEmpty(), Merchant::getName, keyword)
                .orderByDesc(Merchant::getId);
        Page<Merchant> p = merchantMapper.selectPage(new Page<>(page, pageSize), w);
        // 不返回密码
        p.getRecords().forEach(m -> m.setPassword(null));
        return Result.success(PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords()));
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody Merchant merchant) {
        if (merchant.getId() == null) {
            merchant.setPassword(BCrypt.hashpw(
                    merchant.getPassword() != null ? merchant.getPassword() : "admin123"));
            merchantMapper.insert(merchant);
        } else {
            if (merchant.getPassword() != null && !merchant.getPassword().isEmpty()) {
                merchant.setPassword(BCrypt.hashpw(merchant.getPassword()));
            } else {
                merchant.setPassword(null); // 不改密码
            }
            merchantMapper.updateById(merchant);
        }
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<Void> delete(@RequestParam Long id) {
        merchantMapper.deleteById(id);
        return Result.success();
    }

    @PutMapping("/status")
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        Merchant m = new Merchant();
        m.setId(id);
        m.setStatus(status);
        merchantMapper.updateById(m);
        return Result.success();
    }
}
