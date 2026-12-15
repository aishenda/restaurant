package com.restaurant.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.BizException;
import com.restaurant.entity.Merchant;
import com.restaurant.mapper.MerchantMapper;
import com.restaurant.service.MerchantService;
import com.restaurant.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantMapper merchantMapper;
    private final TokenUtil tokenUtil;

    @Override
    public String login(String username, String password) {
        Merchant m = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getUsername, username));
        if (m == null || m.getStatus() != 1) {
            throw new BizException("账号或密码错误");
        }
        if (!BCrypt.checkpw(password, m.getPassword())) {
            throw new BizException("账号或密码错误");
        }
        return tokenUtil.createMerchantToken(m.getId());
    }

    @Override
    public void logout(String token) {
        tokenUtil.removeMerchantToken(token);
    }

    @Override
    public Merchant getById(Long id) {
        return merchantMapper.selectById(id);
    }
}
