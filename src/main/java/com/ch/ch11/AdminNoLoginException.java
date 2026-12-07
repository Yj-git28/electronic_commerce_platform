package com.ch.ch11;

/**
 * 后台未登录异常：与前台 NoLoginException 区分，统一跳转后台登录页
 */
public class AdminNoLoginException extends RuntimeException {
    public AdminNoLoginException(String message) {
        super(message);
    }
}
