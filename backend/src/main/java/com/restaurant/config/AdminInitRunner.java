package com.restaurant.config;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.entity.AdminUser;
import com.restaurant.entity.Merchant;
import com.restaurant.mapper.AdminUserMapper;
import com.restaurant.mapper.MerchantMapper;
import com.restaurant.mapper.StaffMapper;
import com.restaurant.entity.Staff;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时自动初始化管理员 + 商户账号
 * 管理员: admin / admin123
 * 商户: merchant / admin123
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitRunner implements CommandLineRunner {

    private final AdminUserMapper adminUserMapper;
    private final MerchantMapper merchantMapper;
    private final StaffMapper staffMapper;

    @Override
    public void run(String... args) {
        // 管理员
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
            admin.setPassword(BCrypt.hashpw("admin123"));
            adminUserMapper.updateById(admin);
            log.info("[INIT] 管理员账号已就绪: admin / admin123");
        }

        // 商户
        Merchant merchant = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getUsername, "merchant"));
        if (merchant == null) {
            Merchant m = new Merchant();
            m.setUsername("merchant");
            m.setPassword(BCrypt.hashpw("admin123"));
            m.setName("悦味轩餐饮管理有限公司");
            m.setPhone("400-888-6688");
            m.setStatus(1);
            merchantMapper.insert(m);
            log.info("[INIT] 商户账号已创建: merchant / admin123");
        } else {
            merchant.setPassword(BCrypt.hashpw("admin123"));
            merchantMapper.updateById(merchant);
            log.info("[INIT] 商户账号已就绪: merchant / admin123");
        }
    }
}
