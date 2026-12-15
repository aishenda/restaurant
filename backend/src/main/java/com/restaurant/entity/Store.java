package com.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门店实体
 */
@Data
@TableName("sys_store")
public class Store {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属商户 */
    private Long merchantId;

    private String name;

    private String phone;

    private String address;

    private Double lat;

    private Double lng;

    private String businessHours;

    private String notice;

    private String logo;

    /** 0禁用 1启用 */
    private Integer status;

    private Integer sort;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
