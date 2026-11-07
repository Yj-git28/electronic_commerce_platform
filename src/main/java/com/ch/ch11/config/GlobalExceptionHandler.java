package com.ch.ch11.config;

import com.ch.ch11.NoLoginException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * 全局异常处理：未登录异常统一跳转前台登录页
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoLoginException.class)
    public String handleNoLogin(NoLoginException e) {
        return "redirect:/before/login";
    }
}
