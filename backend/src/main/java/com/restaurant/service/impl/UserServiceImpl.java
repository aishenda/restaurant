package com.restaurant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.BizException;
import com.restaurant.common.ResultCode;
import com.restaurant.dto.LoginDTO;
import com.restaurant.dto.UpdateProfileDTO;
import com.restaurant.entity.User;
import com.restaurant.mapper.UserMapper;
import com.restaurant.service.UserService;
import com.restaurant.util.TokenUtil;
import com.restaurant.util.WxAuthUtil;
import com.restaurant.vo.LoginVO;
import com.restaurant.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final com.restaurant.mapper.StoreMapper storeMapper;
    private final com.restaurant.mapper.MerchantMapper merchantMapper;
    private final WxAuthUtil wxAuthUtil;
    private final TokenUtil tokenUtil;

    @Override
    public LoginVO login(LoginDTO dto) {
        // 1. 根据当前门店找商户的 AppID/AppSecret
        Long storeId = com.restaurant.config.interceptor.StoreContext.getStoreId();
        String merchantAppId = null;
        String merchantAppSecret = null;
        Long merchantId = 0L;
        if (storeId != null) {
            com.restaurant.entity.Store store = storeMapper.selectById(storeId);
            if (store != null) {
                merchantId = store.getMerchantId();
                com.restaurant.entity.Merchant merchant = merchantMapper.selectById(merchantId);
                if (merchant != null && merchant.getAppId() != null && !merchant.getAppId().isEmpty()) {
                    merchantAppId = merchant.getAppId();
                    merchantAppSecret = merchant.getAppSecret();
                }
            }
        }

        // 2. 微信 code 换 openid（用商户的密钥）
        String openid = wxAuthUtil.code2Session(dto.getCode(), merchantAppId, merchantAppSecret);

        // 3. 同一微信在同一商户下只允许一个用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getOpenid, openid)
                        .eq(User::getMerchantId, merchantId));
        boolean isNew = false;
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setMerchantId(merchantId);
            user.setStoreId(storeId != null ? storeId : 0L);
            user.setNickname(dto.getNickname() != null ? dto.getNickname() : "微信用户" + openid.substring(openid.length() - 6));
            user.setAvatar(dto.getAvatar() != null ? dto.getAvatar() : "");
            user.setGender(dto.getGender() != null ? dto.getGender() : 0);
            user.setLastLoginAt(LocalDateTime.now());
            userMapper.insert(user);
            isNew = true;
            log.info("新用户注册 openid={}", openid);
        } else {
            // 更新登录时间、资料、当前门店
            if (dto.getNickname() != null) {
                user.setNickname(dto.getNickname());
            }
            if (dto.getAvatar() != null) {
                user.setAvatar(dto.getAvatar());
            }
            if (storeId != null && !storeId.equals(user.getStoreId())) {
                user.setStoreId(storeId);
            }
            user.setLastLoginAt(LocalDateTime.now());
            userMapper.updateById(user);
        }

        // 3. 签发 token
        String token = tokenUtil.createToken(user.getId());

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setNewUser(isNew);
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        return vo;
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        return vo;
    }

    @Override
    public void updateProfile(Long userId, UpdateProfileDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getAvatar() != null) {
            user.setAvatar(dto.getAvatar());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }
        userMapper.updateById(user);
    }

    @Override
    public void logout(String token) {
        tokenUtil.removeToken(token);
    }
}
