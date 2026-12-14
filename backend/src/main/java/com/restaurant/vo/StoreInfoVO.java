package com.restaurant.vo;

import lombok.Data;

import java.util.List;

/**
 * 门店信息返回
 */
@Data
public class StoreInfoVO {

    /** 门店名称 */
    private String storeName;

    /** 门店电话 */
    private String storePhone;

    /** 门店地址 */
    private String storeAddress;

    /** 门店纬度 */
    private Double storeLat;

    /** 门店经度 */
    private Double storeLng;

    /** 营业时间 */
    private String businessHours;

    /** 门店公告 */
    private String notice;

    /** 可预约时间段 */
    private List<String> timeSlots;

    /** 最少提前预约天数 */
    private Integer minBookingDays;

    /** 最多可提前预约天数 */
    private Integer maxBookingDays;
}
