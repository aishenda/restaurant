package com.restaurant.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单返回
 */
@Data
public class OrderVO {

    private Long id;

    private String orderNo;

    private Integer orderType;

    private Long reservationId;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private BigDecimal payAmount;

    private Integer payStatus;

    private Integer orderStatus;

    private String tableNo;

    private Integer peopleCount;

    private String remark;

    private LocalDateTime payTime;

    private LocalDateTime finishTime;

    private LocalDateTime createTime;

    /** 订单菜品明细 */
    private List<OrderItemVO> items;

    @Data
    public static class OrderItemVO {
        private Long dishId;
        private String dishName;
        private String specName;
        private String image;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
    }
}
