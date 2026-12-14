package com.restaurant.service;

import com.restaurant.dto.LoginDTO;
import com.restaurant.dto.UpdateProfileDTO;
import com.restaurant.vo.LoginVO;
import com.restaurant.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 微信一键登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 获取当前用户信息
     */
    UserVO getUserInfo(Long userId);

    /**
     * 更新用户资料
     */
    void updateProfile(Long userId, UpdateProfileDTO dto);

    /**
     * 退出登录
     */
    void logout(String token);
}
