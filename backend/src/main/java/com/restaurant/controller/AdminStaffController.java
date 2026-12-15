package com.restaurant.controller;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.PageResult;
import com.restaurant.common.Result;
import com.restaurant.config.interceptor.AdminContext;
import com.restaurant.entity.Staff;
import com.restaurant.mapper.StaffMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 后台 - 员工管理
 */
@RestController
@RequestMapping("/admin/staff")
@RequiredArgsConstructor
public class AdminStaffController {

    private final StaffMapper staffMapper;

    @GetMapping("/page")
    public Result<PageResult<Staff>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize) {
        Long merchantId = AdminContext.getMerchantId();
        Long storeId = AdminContext.getStoreId();
        LambdaQueryWrapper<Staff> w = new LambdaQueryWrapper<Staff>()
                .like(keyword != null && !keyword.isEmpty(), Staff::getRealName, keyword)
                .eq(merchantId != null, Staff::getMerchantId, merchantId)
                .eq(storeId != null, Staff::getStoreId, storeId)
                .orderByDesc(Staff::getId);
        Page<Staff> p = staffMapper.selectPage(new Page<>(page, pageSize), w);
        p.getRecords().forEach(s -> s.setPassword(null));
        return Result.success(PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), p.getRecords()));
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody Staff staff) {
        if (staff.getId() == null) {
            staff.setPassword(BCrypt.hashpw(
                    staff.getPassword() != null ? staff.getPassword() : "123456"));
            if (staff.getMerchantId() == null) {
                staff.setMerchantId(AdminContext.getMerchantId());
            }
            staffMapper.insert(staff);
        } else {
            if (staff.getPassword() != null && !staff.getPassword().isEmpty()) {
                staff.setPassword(BCrypt.hashpw(staff.getPassword()));
            } else {
                staff.setPassword(null);
            }
            staffMapper.updateById(staff);
        }
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result<Void> delete(@RequestParam Long id) {
        staffMapper.deleteById(id);
        return Result.success();
    }

    @PutMapping("/status")
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        Staff s = new Staff();
        s.setId(id);
        s.setStatus(status);
        staffMapper.updateById(s);
        return Result.success();
    }
}
