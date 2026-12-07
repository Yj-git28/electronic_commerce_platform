package com.ch.ch11.controller.admin;

import com.ch.ch11.entity.OrderBase;
import com.ch.ch11.entity.PageBean;
import com.ch.ch11.service.admin.AdminOrderService;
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
 * 后台订单管理：列表、筛选、详情、发货
 */
@Controller
@RequestMapping("/admin/order")
public class AdminOrderController extends AdminBaseController {

    @Autowired
    private AdminOrderService adminOrderService;

    /**
     * 订单列表：按状态/用户/订单号筛选、分页
     */
    @GetMapping("/list")
    public String list(@RequestParam(required = false) Integer status,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") String page,
                       Model model) {
        PageBean<OrderBase> pageBean = adminOrderService.findPage(
                status, keyword, MyUtil.toInt(page, 1), AdminOrderService.DEFAULT_PAGE_SIZE);
        model.addAttribute("pageBean", pageBean);
        model.addAttribute("status", status);
        model.addAttribute("keyword", keyword);
        return "admin/orderList";
    }

    @GetMapping("/detail")
    public String detail(@RequestParam Integer id, Model model) {
        OrderBase order = adminOrderService.getDetail(id);
        if (order == null) {
            return "redirect:/admin/order/list";
        }
        model.addAttribute("order", order);
        return "admin/orderDetail";
    }

    /**
     * 发货：待发货 -> 已发货
     */
    @PostMapping("/ship")
    public String ship(@RequestParam Integer id, RedirectAttributes redirectAttributes) {
        adminOrderService.ship(id);
        redirectAttributes.addFlashAttribute("msg", "订单已发货");
        return "redirect:/admin/order/detail?id=" + id;
    }
}
