package com.restaurant.vo;

import lombok.Data;

/**
 * 登录返回
 */
@Data
public class LoginVO {

    /** 登录token，后续请求放 header: token */
    private String token;

    /** 用户ID */
    private Long userId;

    /** 是否新用户 */
    private Boolean newUser;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;
}
