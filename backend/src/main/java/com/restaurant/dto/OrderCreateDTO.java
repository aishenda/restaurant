package com.restaurant.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 创建订单请求
 */
@Data
public class OrderCreateDTO {

    /** 订单类型 1堂食点单 2预点单 */
    @NotNull(message = "订单类型不能为空")
    private Integer orderType;

    /** 关联预约ID(预点单时必填) */
    private Long reservationId;

    /** 桌号 */
    @Size(max = 16, message = "桌号过长")
    private String tableNo;

    /** 用餐人数 */
    @Min(value = 1, message = "至少1人")
    private Integer peopleCount;

    /** 订单备注 */
    @Size(max = 256, message = "备注过长")
    private String remark;

    /** 下单菜品列表 */
    @NotEmpty(message = "下单菜品不能为空")
    @Valid
    private List<Item> items;

    @Data
    public static class Item {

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
}
