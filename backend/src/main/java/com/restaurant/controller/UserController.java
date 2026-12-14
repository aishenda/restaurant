package com.restaurant.controller;

import com.restaurant.common.Result;
import com.restaurant.config.interceptor.AuthCheck;
import com.restaurant.config.interceptor.UserContext;
import com.restaurant.dto.LoginDTO;
import com.restaurant.dto.UpdateProfileDTO;
import com.restaurant.service.UserService;
import com.restaurant.vo.LoginVO;
import com.restaurant.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 用户接口
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 微信一键登录（公开接口）
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    @AuthCheck
    public Result<UserVO> getUserInfo() {
        Long userId = UserContext.requireUserId();
        return Result.success(userService.getUserInfo(userId));
    }

    /**
     * 更新用户资料
     */
    @PutMapping("/profile")
    @AuthCheck
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileDTO dto) {
        userService.updateProfile(UserContext.requireUserId(), dto);
        return Result.success();
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    @AuthCheck
    public Result<Void> logout(@RequestHeader(value = "token", required = false) String token) {
        userService.logout(token);
        return Result.success();
    }
}
