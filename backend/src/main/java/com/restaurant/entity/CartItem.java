package com.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 购物车实体
 */
@Data
@TableName("biz_cart_item")
public class CartItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属门店ID */
    private Long storeId;

    /** 用户ID */
    private Long userId;

    /** 菜品ID */
    private Long dishId;

    /** 规格ID 可为空 */
    private Long specId;

    /** 数量 */
    private Integer quantity;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
