package com.restaurant.vo;

import lombok.Data;

/**
 * 用户信息返回
 */
@Data
public class UserVO {

    private Long id;

    private String nickname;

    private String avatar;

    private String phone;

    private Integer gender;
}
