package com.restaurant.util;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;

import java.time.LocalDateTime;

/**
 * 单号生成工具
 */
public class OrderNoUtil {

    private OrderNoUtil() {
    }

    /**
     * 生成订单号：DD + yyyyMMddHHmmss + 6位随机
     */
    public static String genOrderNo() {
        return "DD" + LocalDateTimeUtil.format(LocalDateTime.now(), DatePattern.PURE_DATETIME_PATTERN)
                + StrUtil.sub(IdUtil.fastSimpleUUID(), 0, 6).toUpperCase();
    }

    /**
     * 生成预约单号：YY + yyyyMMddHHmmss + 6位随机
     */
    public static String genReservationNo() {
        return "YY" + LocalDateTimeUtil.format(LocalDateTime.now(), DatePattern.PURE_DATETIME_PATTERN)
                + StrUtil.sub(IdUtil.fastSimpleUUID(), 0, 6).toUpperCase();
    }
}
