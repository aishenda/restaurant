package com.restaurant.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约返回
 */
@Data
public class ReservationVO {

    private Long id;

    private String reservationNo;

    private String name;

    private String phone;

    private Integer peopleCount;

    private LocalDate reservationDate;

    private String reservationTime;

    private String remark;

    /** 状态 0待确认 1已确认 2已取消 3已完成 4已拒绝 */
    private Integer status;

    private String statusText;

    private String cancelReason;

    private LocalDateTime createTime;
}
