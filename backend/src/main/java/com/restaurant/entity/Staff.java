package com.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门店员工实体
 */
@Data
@TableName("sys_staff")
public class Staff {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long storeId;

    private Long merchantId;

    private String username;

    @JsonIgnore
    private String password;

    private String realName;

    private String phone;

    /** 角色: store_manager / cashier */
    private String role;

    /** 关联角色ID */
    private Long roleId;

    /** 0禁用 1启用 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
