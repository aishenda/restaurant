package com.restaurant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约实体
 */
@Data
@TableName("biz_reservation")
public class Reservation {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属门店ID */
    private Long storeId;

    /** 预约单号 */
    private String reservationNo;

    /** 用户ID */
    private Long userId;

    /** 联系人姓名 */
    private String name;

    /** 联系电话 */
    private String phone;

    /** 用餐人数 */
    private Integer peopleCount;

    /** 预约日期 */
    private LocalDate reservationDate;

    /** 预约时间段 如:18:00-19:00 */
    private String reservationTime;

    /** 备注 */
    private String remark;

    /** 状态 0待确认 1已确认 2已取消 3已完成 4已拒绝 */
    private Integer status;

    /** 取消原因 */
    private String cancelReason;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
