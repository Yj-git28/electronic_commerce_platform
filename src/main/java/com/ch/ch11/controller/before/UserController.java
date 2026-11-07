package com.ch.ch11.controller.before;

import com.ch.ch11.entity.Busertable;
import com.ch.ch11.service.before.BusertableService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 用户中心：个人信息维护、修改密码（需要登录）
 */
@Controller
@RequestMapping("/before/user")
public class UserController extends BeforeBaseController {

    @Autowired
    private BusertableService busertableService;

    /**
     * 个人信息页
     */
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Busertable loginUser = (Busertable) session.getAttribute("user");
        model.addAttribute("user", busertableService.findById(loginUser.getBid()));
        return "before/profile";
    }

    /**
     * 修改个人信息，并同步刷新 session 中的用户对象
     */
    @PostMapping("/update")
    public String update(Busertable user,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Busertable loginUser = (Busertable) session.getAttribute("user");
        user.setBid(loginUser.getBid());
        busertableService.updateProfile(user);
        session.setAttribute("user", busertableService.findById(loginUser.getBid()));
        redirectAttributes.addFlashAttribute("msg", "个人信息修改成功");
        return "redirect:/before/user/profile";
    }

    /**
     * 修改密码页
     */
    @GetMapping("/password")
    public String password() {
        return "before/password";
    }

    /**
     * 提交修改密码
     */
    @PostMapping("/password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Busertable loginUser = (Busertable) session.getAttribute("user");
        boolean success = busertableService.changePassword(
                loginUser.getBid(), oldPassword, newPassword);
        if (!success) {
            redirectAttributes.addFlashAttribute("msg", "原密码错误");
            return "redirect:/before/user/password";
        }
        redirectAttributes.addFlashAttribute("msg", "密码修改成功");
        return "redirect:/before/user/password";
    }
}
