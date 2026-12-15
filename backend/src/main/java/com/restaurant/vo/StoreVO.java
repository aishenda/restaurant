package com.restaurant.vo;

import lombok.Data;

@Data
public class StoreVO {
    private Long id;
    private Long merchantId;
    private String name;
    private String phone;
    private String address;
    private Double lat;
    private Double lng;
    private String businessHours;
    private String notice;
    private String logo;
    private Integer status;
}
