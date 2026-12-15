package com.restaurant.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.Result;
import com.restaurant.config.interceptor.AdminContext;
import com.restaurant.entity.Role;
import com.restaurant.mapper.RoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 后台 - 商户自定义角色管理
 */
@RestController
@RequestMapping("/admin/role")
@RequiredArgsConstructor
public class AdminRoleController {

    private final RoleMapper roleMapper;

    /** 角色列表（按商户过滤） */
    @GetMapping("/list")
    public Result<List<Role>> list() {
        Long merchantId = AdminContext.getMerchantId();
        LambdaQueryWrapper<Role> w = new LambdaQueryWrapper<Role>()
                .eq(merchantId != null, Role::getMerchantId, merchantId)
                .orderByAsc(Role::getSort);
        return Result.success(roleMapper.selectList(w));
    }

    /** 保存角色 */
    @PostMapping("/save")
    public Result<Void> save(@RequestBody Role role) {
        Long merchantId = AdminContext.getMerchantId();
        if (role.getId() == null) {
            // 超管可指定 merchantId，商户自动关联自己
            if (merchantId != null) {
                role.setMerchantId(merchantId);
            } else if (role.getMerchantId() == null) {
                role.setMerchantId(0L);
            }
            if (role.getPermissions() == null) role.setPermissions("[]");
            if (role.getSort() == null) role.setSort(0);
            if (role.getStatus() == null) role.setStatus(1);
            roleMapper.insert(role);
        } else {
            roleMapper.updateById(role);
        }
        return Result.success();
    }

    /** 删除角色 */
    @DeleteMapping("/delete")
    public Result<Void> delete(@RequestParam Long id) {
        roleMapper.deleteById(id);
        return Result.success();
    }

    /** 获取指定角色的权限 */
    @GetMapping("/permissions")
    public Result<String> permissions(@RequestParam Long id) {
        Role role = roleMapper.selectById(id);
        return Result.success(role != null ? role.getPermissions() : "[]");
    }
}
