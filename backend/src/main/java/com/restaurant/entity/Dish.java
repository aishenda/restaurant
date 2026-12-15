package com.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品实体
 */
@Data
@TableName("biz_dish")
public class Dish {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属门店ID */
    private Long storeId;

    /** 分类ID */
    private Long categoryId;

    /** 菜品名称 */
    private String name;

    /** 菜品描述 */
    private String description;

    /** 菜品图片 */
    private String image;

    /** 基础价格(元) */
    private BigDecimal price;

    /** 状态 0下架 1上架 */
    private Integer status;

    /** 排序值 越大越前 */
    private Integer sort;

    /** 销量 */
    private Integer sales;

    /** 是否推荐 0否 1是 */
    private Integer isRecommend;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
