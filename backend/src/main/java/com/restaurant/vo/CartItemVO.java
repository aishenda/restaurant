package com.restaurant.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车项返回
 */
@Data
public class CartItemVO {

    private Long id;

    private Long dishId;

    private Long specId;

    private String dishName;

    private String specName;

    private String image;

    /** 单价 */
    private BigDecimal price;

    private Integer quantity;

    /** 小计 */
    private BigDecimal subtotal;
}
