package com.restaurant.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 加入购物车请求
 */
@Data
public class CartAddDTO {

    /** 菜品ID */
    @NotNull(message = "菜品ID不能为空")
    private Long dishId;

    /** 规格ID 可为空 */
    private Long specId;

    /** 数量 */
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity;
}
