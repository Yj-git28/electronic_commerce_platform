package com.ch.ch11.util;

import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * MD5 加密工具类（基于 Spring 内置 DigestUtils，无需额外依赖）
 */
public class MD5Util {

    private MD5Util() {
    }

    /**
     * 对明文进行 MD5 加密，返回32位小写十六进制字符串
     */
    public static String md5(String source) {
        if (source == null) {
            source = "";
        }
        return DigestUtils.md5DigestAsHex(source.getBytes(StandardCharsets.UTF_8));
    }
}
