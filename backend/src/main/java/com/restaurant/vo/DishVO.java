package com.restaurant.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品详情返回
 */
@Data
public class DishVO {

    private Long id;

    private Long categoryId;

    private String categoryName;

    private String name;

    private String description;

    private String image;

    private BigDecimal price;

    private Integer sales;

    private Integer isRecommend;

    /** 规格列表 */
    private List<SpecVO> specs;

    @Data
    public static class SpecVO {
        private Long id;
        private String name;
        private BigDecimal price;
    }
}
