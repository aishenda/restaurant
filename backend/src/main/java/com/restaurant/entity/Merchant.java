package com.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商户实体
 */
@Data
@TableName("sys_merchant")
public class Merchant {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    @JsonIgnore
    private String password;

    /** 商户名称 */
    private String name;

    private String phone;

    /** 微信小程序AppID */
    private String appId;

    /** 微信小程序AppSecret */
    @JsonIgnore
    private String appSecret;

    /** 0禁用 1启用 */
    private Integer status;

    /** 套餐到期时间 */
    private LocalDateTime expireAt;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
