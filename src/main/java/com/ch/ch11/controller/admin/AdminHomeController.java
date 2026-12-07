package com.ch.ch11.controller.admin;

import com.ch.ch11.service.admin.AdminOrderService;
import com.ch.ch11.service.admin.AdminStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 后台首页
 */
@Controller
@RequestMapping("/admin")
public class AdminHomeController extends AdminBaseController {

    @Autowired
    private AdminStatsService adminStatsService;
    @Autowired
    private AdminOrderService adminOrderService;

    @GetMapping("/index")
    public String index(Model model) {
        model.addAttribute("summary", adminStatsService.summary());
        model.addAttribute("recentOrders", adminOrderService.findPage(null, null, 1, 5).getList());
        return "admin/index";
    }

    /**
     * /admin 直接进入后台首页（未登录时由 AdminBaseController 拦截）
     */
    @GetMapping({"", "/"})
    public String root() {
        return "redirect:/admin/index";
    }
}
