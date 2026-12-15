package com.restaurant.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.Result;
import com.restaurant.entity.RolePermission;
import com.restaurant.mapper.RolePermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 后台 - 权限管理
 */
@RestController
@RequestMapping("/admin/permission")
@RequiredArgsConstructor
public class AdminPermissionController {

    private final RolePermissionMapper rolePermissionMapper;

    /** 获取指定角色的权限列表 */
    @GetMapping("/list")
    public Result<List<String>> list(@RequestParam String role) {
        List<RolePermission> perms = rolePermissionMapper.selectList(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRole, role));
        return Result.success(perms.stream().map(RolePermission::getPermission)
                .collect(java.util.stream.Collectors.toList()));
    }

    /** 保存角色权限（全量替换） */
    @PostMapping("/save")
    public Result<Void> save(@RequestBody Map<String, Object> body) {
        String role = (String) body.get("role");
        @SuppressWarnings("unchecked")
        List<String> permissions = (List<String>) body.get("permissions");
        if (role == null || "admin".equals(role)) {
            return Result.fail("超管权限不可修改");
        }
        // 删除旧权限
        rolePermissionMapper.delete(
                new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRole, role));
        // 插入新权限
        if (permissions != null) {
            for (String perm : permissions) {
                RolePermission rp = new RolePermission();
                rp.setRole(role);
                rp.setPermission(perm);
                rolePermissionMapper.insert(rp);
            }
        }
        return Result.success();
    }

    /** 获取所有角色的权限汇总 */
    @GetMapping("/all")
    public Result<Map<String, List<String>>> all() {
        List<RolePermission> all = rolePermissionMapper.selectList(null);
        Map<String, List<String>> map = new java.util.LinkedHashMap<>();
        for (RolePermission rp : all) {
            map.computeIfAbsent(rp.getRole(), k -> new java.util.ArrayList<>()).add(rp.getPermission());
        }
        return Result.success(map);
    }
}
