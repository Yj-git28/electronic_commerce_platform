package com.ch.ch11.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 后台控制器增强：业务异常（IllegalStateException）回退到来源页并提示
 */
@ControllerAdvice(basePackages = "com.ch.ch11.controller.admin")
public class AdminModelAdvice {

    @ExceptionHandler(IllegalStateException.class)
    public String handleBusiness(IllegalStateException e,
                                 RedirectAttributes redirectAttributes,
                                 HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("msg", e.getMessage());
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/admin/index");
    }
}
