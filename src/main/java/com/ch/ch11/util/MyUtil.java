package com.ch.ch11.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 通用工具类：字符串判空、安全转整数、订单号生成等
 */
public class MyUtil {

    private static final DateTimeFormatter ORDER_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private MyUtil() {
    }

    /**
     * 字符串是否为空（null 或去除空白后长度为0）
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * 字符串是否非空
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * 安全转 int，转换失败时返回默认值
     */
    public static int toInt(String str, int defaultValue) {
        if (isEmpty(str)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 生成订单号：EC + 14位时间戳 + 4位随机数，共18位
     */
    public static String generateOrderNumber() {
        return "EC" + LocalDateTime.now().format(ORDER_TIME_FORMATTER)
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
