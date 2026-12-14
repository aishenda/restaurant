package com.restaurant.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 微信登录请求
 */
@Data
public class LoginDTO {

    /** wx.login() 获取的临时凭证 */
    @NotBlank(message = "code不能为空")
    private String code;

    /** 昵称(可选，用户授权后提交) */
    private String nickname;

    /** 头像URL(可选) */
    private String avatar;

    /** 性别 0未知 1男 2女 */
    private Integer gender;
}
