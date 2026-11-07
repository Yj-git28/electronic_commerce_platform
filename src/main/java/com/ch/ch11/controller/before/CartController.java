package com.ch.ch11.controller.before;

import com.ch.ch11.entity.Busertable;
import com.ch.ch11.service.before.CartService;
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
 * 购物车控制器（需要登录，继承 BeforeBaseController）
 */
@Controller
@RequestMapping("/before/cart")
public class CartController extends BeforeBaseController {

    @Autowired
    private CartService cartService;

    /**
     * 购物车列表
     */
    @GetMapping("/list")
    public String list(HttpSession session, Model model) {
        Busertable user = (Busertable) session.getAttribute("user");
        model.addAttribute("carts", cartService.list(user.getBid()));
        return "before/cart";
    }

    /**
     * 加入购物车
     */
    @PostMapping("/add")
    public String add(@RequestParam Integer pid,
                      @RequestParam(defaultValue = "1") Integer num,
                      HttpSession session,
                      RedirectAttributes redirectAttributes) {
        Busertable user = (Busertable) session.getAttribute("user");
        cartService.add(user.getBid(), pid, num);
        redirectAttributes.addFlashAttribute("msg", "已加入购物车");
        return "redirect:/before/cart/list";
    }

    /**
     * 修改购物车数量
     */
    @PostMapping("/update")
    public String update(@RequestParam Integer id,
                         @RequestParam Integer num,
                         HttpSession session) {
        Busertable user = (Busertable) session.getAttribute("user");
        cartService.updateNum(user.getBid(), id, num);
        return "redirect:/before/cart/list";
    }

    /**
     * 删除购物车记录
     */
    @GetMapping("/delete")
    public String delete(@RequestParam Integer id, HttpSession session) {
        Busertable user = (Busertable) session.getAttribute("user");
        cartService.delete(user.getBid(), id);
        return "redirect:/before/cart/list";
    }
}
