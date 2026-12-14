package com.restaurant.common;

import lombok.Getter;

/**
 * 统一返回状态码
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),

    // 参数校验 4xx
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),

    // 业务 5xxx
    USER_NOT_EXIST(5001, "用户不存在"),
    LOGIN_FAILED(5002, "登录失败"),
    TOKEN_INVALID(5003, "登录凭证无效"),
    DUPLICATE_SUBMIT(5004, "请勿重复提交"),
    CART_EMPTY(5005, "购物车为空"),
    DISH_OFF_SHELF(5006, "菜品已下架"),
    ORDER_STATUS_ERROR(5007, "订单状态不允许此操作"),
    RESERVATION_FULL(5008, "该时段已约满"),
    RESERVATION_STATUS_ERROR(5009, "预约状态不允许此操作"),
    STOCK_NOT_ENOUGH(5010, "库存不足");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
