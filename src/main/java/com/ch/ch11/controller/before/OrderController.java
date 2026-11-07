package com.ch.ch11.controller.before;

import com.ch.ch11.entity.Busertable;
import com.ch.ch11.entity.Cart;
import com.ch.ch11.entity.Product;
import com.ch.ch11.service.before.CartService;
import com.ch.ch11.service.before.OrderService;
import com.ch.ch11.service.before.ProductService;
import com.ch.ch11.util.MyUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单控制器（需要登录）
 */
@Controller
@RequestMapping("/before/order")
public class OrderController extends BeforeBaseController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private CartService cartService;
    @Autowired
    private ProductService productService;

    /**
     * 订单确认页（结算）
     * 支持两种来源：购物车勾选 cartIds；商品详情直接购买 buyPid + buyNum
     */
    @GetMapping("/checkout")
    public String checkout(@RequestParam(required = false) String cartIds,
                           @RequestParam(required = false) Integer buyPid,
                           @RequestParam(required = false) Integer buyNum,
                           HttpSession session,
                           Model model) {
        Busertable user = (Busertable) session.getAttribute("user");
        List<Cart> carts = new ArrayList<>();

        if (MyUtil.isNotEmpty(cartIds)) {
            List<Integer> ids = new ArrayList<>();
            for (String item : cartIds.split(",")) {
                if (MyUtil.isNotEmpty(item)) {
                    ids.add(Integer.parseInt(item.trim()));
                }
            }
            carts = cartService.findByIds(ids, user.getBid());
            model.addAttribute("cartIds", String.join(",",
                    ids.stream().map(String::valueOf).toList()));
        } else if (buyPid != null) {
            Product product = productService.findById(buyPid);
            if (product == null || product.getStatus() != 1) {
                return "redirect:/before/index";
            }
            if (buyNum == null || buyNum < 1) {
                buyNum = 1;
            }
            Cart cart = new Cart();
            cart.setPid(buyPid);
            cart.setNum(buyNum);
            cart.setProduct(product);
            carts.add(cart);
            model.addAttribute("buyPid", buyPid);
            model.addAttribute("buyNum", buyNum);
        }

        if (carts.isEmpty()) {
            return "redirect:/before/cart/list";
        }
        model.addAttribute("carts", carts);
        // 计算订单总金额
        java.math.BigDecimal totalAmount = carts.stream()
                .map(Cart::getSubtotal)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        model.addAttribute("totalAmount", totalAmount);
        return "before/checkout";
    }

    /**
     * 提交订单
     */
    @PostMapping("/create")
    public String create(@RequestParam(required = false) String cartIds,
                         @RequestParam(required = false) Integer buyPid,
                         @RequestParam(required = false) Integer buyNum,
                         @RequestParam String receiver,
                         @RequestParam String phone,
                         @RequestParam String address,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Busertable user = (Busertable) session.getAttribute("user");
        List<Integer> ids = new ArrayList<>();
        if (MyUtil.isNotEmpty(cartIds)) {
            for (String item : cartIds.split(",")) {
                if (MyUtil.isNotEmpty(item)) {
                    ids.add(Integer.parseInt(item.trim()));
                }
            }
        }
        var order = orderService.createOrder(user.getBid(),
                ids.isEmpty() ? null : ids, buyPid, buyNum,
                receiver, phone, address);
        redirectAttributes.addFlashAttribute("msg", "下单成功");
        return "redirect:/before/order/detail?id=" + order.getId();
    }

    /**
     * 我的订单
     */
    @GetMapping("/list")
    public String list(HttpSession session, Model model) {
        Busertable user = (Busertable) session.getAttribute("user");
        model.addAttribute("orders", orderService.listOrders(user.getBid()));
        return "before/orders";
    }

    /**
     * 订单详情
     */
    @GetMapping("/detail")
    public String detail(@RequestParam Integer id,
                         HttpSession session,
                         Model model) {
        Busertable user = (Busertable) session.getAttribute("user");
        var order = orderService.getOrderDetail(id, user.getBid());
        if (order == null) {
            return "redirect:/before/order/list";
        }
        model.addAttribute("order", order);
        return "before/orderDetail";
    }

    /**
     * 确认收货
     */
    @GetMapping("/confirm")
    public String confirm(@RequestParam Integer id,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        Busertable user = (Busertable) session.getAttribute("user");
        orderService.confirmReceipt(id, user.getBid());
        redirectAttributes.addFlashAttribute("msg", "已确认收货");
        return "redirect:/before/order/detail?id=" + id;
    }

    /**
     * 取消订单
     */
    @GetMapping("/cancel")
    public String cancel(@RequestParam Integer id,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Busertable user = (Busertable) session.getAttribute("user");
        orderService.cancelOrder(id, user.getBid());
        redirectAttributes.addFlashAttribute("msg", "订单已取消");
        return "redirect:/before/order/detail?id=" + id;
    }

    /**
     * 删除订单
     */
    @GetMapping("/delete")
    public String delete(@RequestParam Integer id,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Busertable user = (Busertable) session.getAttribute("user");
        orderService.deleteOrder(id, user.getBid());
        redirectAttributes.addFlashAttribute("msg", "订单已删除");
        return "redirect:/before/order/list";
    }
}
