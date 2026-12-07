package com.ch.ch11.config;

import com.ch.ch11.AdminNoLoginException;
import com.ch.ch11.NoLoginException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * 全局异常处理：
 * 1. 前台未登录跳转前台登录页
 * 2. 后台未登录跳转后台登录页
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AdminNoLoginException.class)
    public String handleAdminNoLogin(AdminNoLoginException e) {
        return "redirect:/admin/login";
    }

    @ExceptionHandler(NoLoginException.class)
    public String handleNoLogin(NoLoginException e) {
        return "redirect:/before/login";
    }
}
