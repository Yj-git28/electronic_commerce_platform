package com.ch.ch11.controller.before;

import com.ch.ch11.entity.Busertable;
import com.ch.ch11.service.before.BusertableService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 前台登录、注册、退出（本控制器不继承 BeforeBaseController，允许匿名访问）
 */
@Controller
@RequestMapping("/before")
public class BeforeLoginController {

    @Autowired
    private BusertableService busertableService;

    @GetMapping("/login")
    public String toLogin() {
        return "before/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String bemail,
                        @RequestParam String bpwd,
                        @RequestParam String validateCode,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        // 1. 校验验证码（忽略大小写）
        String sessionCode = (String) session.getAttribute("validateCode");
        if (sessionCode == null || !sessionCode.equalsIgnoreCase(validateCode)) {
            redirectAttributes.addFlashAttribute("msg", "验证码错误");
            return "redirect:/before/login";
        }
        // 2. 校验账号密码（service 内部做 MD5 比对）
        Busertable user = busertableService.login(bemail, bpwd);
        if (user != null) {
            session.setAttribute("user", user);
            return "redirect:/before/index";
        }
        redirectAttributes.addFlashAttribute("msg", "邮箱或密码错误");
        return "redirect:/before/login";
    }

    @GetMapping("/register")
    public String toRegister() {
        return "before/register";
    }

    @PostMapping("/register")
    public String register(Busertable user,
                           @RequestParam String validateCode,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        // 校验验证码
        String sessionCode = (String) session.getAttribute("validateCode");
        if (sessionCode == null || !sessionCode.equalsIgnoreCase(validateCode)) {
            redirectAttributes.addFlashAttribute("msg", "验证码错误");
            return "redirect:/before/register";
        }
        // 注册（service 内部做邮箱查重与 MD5 加密）
        boolean success = busertableService.register(user);
        if (!success) {
            redirectAttributes.addFlashAttribute("msg", "该邮箱已被注册");
            return "redirect:/before/register";
        }
        redirectAttributes.addFlashAttribute("msg", "注册成功，请登录");
        return "redirect:/before/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("user");
        return "redirect:/before/login";
    }
}
