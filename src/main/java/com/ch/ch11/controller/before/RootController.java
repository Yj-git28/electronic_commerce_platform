package com.ch.ch11.controller.before;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 根路径统一跳转到商城首页
 */
@Controller
public class RootController {

    @GetMapping("/")
    public String root() {
        return "redirect:/before/index";
    }
}
