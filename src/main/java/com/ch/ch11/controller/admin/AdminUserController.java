package com.ch.ch11.controller.admin;

import com.ch.ch11.entity.Busertable;
import com.ch.ch11.entity.PageBean;
import com.ch.ch11.service.admin.AdminUserService;
import com.ch.ch11.util.MyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 后台用户管理：列表、查询、启用/禁用、删除
 */
@Controller
@RequestMapping("/admin/user")
public class AdminUserController extends AdminBaseController {

    @Autowired
    private AdminUserService adminUserService;

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") String page,
                       Model model) {
        PageBean<Busertable> pageBean = adminUserService.findPage(
                keyword, MyUtil.toInt(page, 1), AdminUserService.DEFAULT_PAGE_SIZE);
        model.addAttribute("pageBean", pageBean);
        model.addAttribute("keyword", keyword);
        return "admin/userList";
    }

    /**
     * 启用 / 禁用用户
     */
    @PostMapping("/status")
    public String changeStatus(@RequestParam Integer bid,
                               @RequestParam Integer bstatus,
                               RedirectAttributes redirectAttributes) {
        adminUserService.changeStatus(bid, bstatus);
        redirectAttributes.addFlashAttribute("msg", bstatus == 1 ? "用户已启用" : "用户已禁用");
        return "redirect:/admin/user/list";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Integer bid, RedirectAttributes redirectAttributes) {
        adminUserService.delete(bid);
        redirectAttributes.addFlashAttribute("msg", "用户已删除");
        return "redirect:/admin/user/list";
    }
}
