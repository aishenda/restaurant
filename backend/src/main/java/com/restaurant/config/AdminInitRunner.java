package com.restaurant.config;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.entity.AdminUser;
import com.restaurant.mapper.AdminUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时自动初始化管理员账号
 * 账号: admin / 密码: admin123（首次启动自动创建）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitRunner implements CommandLineRunner {

    private final AdminUserMapper adminUserMapper;

    @Override
    public void run(String... args) {
        AdminUser admin = adminUserMapper.selectOne(
                new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, "admin"));
        if (admin == null) {
            AdminUser a = new AdminUser();
            a.setUsername("admin");
            a.setPassword(BCrypt.hashpw("admin123"));
            a.setRealName("超级管理员");
            a.setStatus(1);
            adminUserMapper.insert(a);
            log.info("[INIT] 管理员账号已创建: admin / admin123");
        } else {
            // 确保密码可用（重置为 admin123，生产请自行修改）
            admin.setPassword(BCrypt.hashpw("admin123"));
            adminUserMapper.updateById(admin);
            log.info("[INIT] 管理员账号已就绪: admin / admin123");
        }
    }
}
