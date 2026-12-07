package com.ch.ch11.controller.admin;

import com.ch.ch11.entity.Admin;
import com.ch.ch11.service.admin.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 后台登录、退出（本控制器不继承 AdminBaseController，允许匿名访问）
 */
@Controller
@RequestMapping("/admin")
public class AdminLoginController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/login")
    public String toLogin() {
        return "admin/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam String validateCode,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        // 1. 校验验证码（忽略大小写）
        String sessionCode = (String) session.getAttribute("validateCode");
        if (sessionCode == null || !sessionCode.equalsIgnoreCase(validateCode)) {
            redirectAttributes.addFlashAttribute("msg", "验证码错误");
            return "redirect:/admin/login";
        }
        session.removeAttribute("validateCode");

        // 2. 校验管理员账号密码
        Admin admin = adminService.login(username, password);
        if (admin == null) {
            redirectAttributes.addFlashAttribute("msg", "账号或密码错误");
            return "redirect:/admin/login";
        }
        session.setAttribute("auser", admin);
        return "redirect:/admin/index";
    }

    /**
     * 安全退出：清空 session 并回到后台登录页
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }
}
