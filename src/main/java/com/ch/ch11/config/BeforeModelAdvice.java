package com.ch.ch11.config;

import com.ch.ch11.entity.ProductType;
import com.ch.ch11.service.before.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 前台控制器增强：
 * 1. 所有前台页面统一注入商品分类（导航栏使用）
 * 2. 业务异常（IllegalStateException）回退到来源页并提示
 */
@ControllerAdvice(basePackages = "com.ch.ch11.controller.before")
public class BeforeModelAdvice {

    @Autowired
    private ProductService productService;

    @ModelAttribute("types")
    public List<ProductType> putTypes() {
        return productService.listTypes();
    }

    @ExceptionHandler(IllegalStateException.class)
    public String handleBusiness(IllegalStateException e,
                                 RedirectAttributes redirectAttributes,
                                 HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("msg", e.getMessage());
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/before/index");
    }
}
