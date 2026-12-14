package com.restaurant.dto;

import lombok.Data;

import javax.validation.constraints.*;

/**
 * 创建预约请求
 */
@Data
public class ReservationCreateDTO {

    /** 联系人姓名 */
    @NotBlank(message = "联系人姓名不能为空")
    @Size(max = 32, message = "姓名过长")
    private String name;

    /** 联系电话 */
    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 用餐人数 */
    @NotNull(message = "用餐人数不能为空")
    @Min(value = 1, message = "至少1人")
    @Max(value = 20, message = "最多20人")
    private Integer peopleCount;

    /** 预约日期 yyyy-MM-dd */
    @NotBlank(message = "预约日期不能为空")
    private String reservationDate;

    /** 预约时间段 如:18:00-19:00 */
    @NotBlank(message = "预约时间段不能为空")
    private String reservationTime;

    /** 备注 */
    @Size(max = 256, message = "备注过长")
    private String remark;
}
