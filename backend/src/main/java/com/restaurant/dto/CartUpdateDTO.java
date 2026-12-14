package com.restaurant.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 更新购物车请求
 */
@Data
public class CartUpdateDTO {

    /** 购物车记录ID */
    @NotNull(message = "购物车ID不能为空")
    private Long id;

    /** 数量，传0表示删除 */
    @NotNull(message = "数量不能为空")
    private Integer quantity;
}
