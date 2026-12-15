package com.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜品分类实体
 */
@Data
@TableName("biz_category")
public class Category {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属门店ID */
    private Long storeId;

    /** 分类名称 */
    private String name;

    /** 分类图标 */
    private String icon;

    /** 排序值 越大越前 */
    private Integer sort;

    /** 状态 0禁用 1启用 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
