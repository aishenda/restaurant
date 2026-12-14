package com.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品规格实体
 */
@Data
@TableName("biz_dish_spec")
public class DishSpec {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 菜品ID */
    private Long dishId;

    /** 规格名称 如:小份/大份 */
    private String name;

    /** 规格价格 */
    private BigDecimal price;

    /** 排序 */
    private Integer sort;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
