package com.ch.ch11.controller.admin;

import com.ch.ch11.entity.PageBean;
import com.ch.ch11.entity.Product;
import com.ch.ch11.service.admin.AdminGoodsService;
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
 * 后台商品管理：列表、新增、修改、删除
 */
@Controller
@RequestMapping("/admin/goods")
public class AdminGoodsController extends AdminBaseController {

    @Autowired
    private AdminGoodsService adminGoodsService;

    /**
     * 商品列表：按名称/类型筛选、分页
     */
    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer typeid,
                       @RequestParam(defaultValue = "1") String page,
                       Model model) {
        PageBean<Product> pageBean = adminGoodsService.findPage(
                keyword, typeid, MyUtil.toInt(page, 1), AdminGoodsService.DEFAULT_PAGE_SIZE);
        model.addAttribute("pageBean", pageBean);
        model.addAttribute("keyword", keyword);
        model.addAttribute("typeid", typeid);
        model.addAttribute("types", adminGoodsService.listTypes());
        return "admin/goodsList";
    }

    /**
     * 新增商品页
     */
    @GetMapping("/add")
    public String addPage(Model model) {
        Product product = new Product();
        product.setStock(0);
        product.setHot(0);
        product.setStatus(1);
        model.addAttribute("product", product);
        model.addAttribute("types", adminGoodsService.listTypes());
        return "admin/goodsForm";
    }

    @PostMapping("/add")
    public String add(Product product, RedirectAttributes redirectAttributes) {
        adminGoodsService.add(product);
        redirectAttributes.addFlashAttribute("msg", "商品添加成功");
        return "redirect:/admin/goods/list";
    }

    /**
     * 修改商品页
     */
    @GetMapping("/edit")
    public String editPage(@RequestParam Integer id, Model model) {
        Product product = adminGoodsService.findById(id);
        if (product == null) {
            return "redirect:/admin/goods/list";
        }
        model.addAttribute("product", product);
        model.addAttribute("types", adminGoodsService.listTypes());
        return "admin/goodsForm";
    }

    @PostMapping("/edit")
    public String edit(Product product, RedirectAttributes redirectAttributes) {
        adminGoodsService.update(product);
        redirectAttributes.addFlashAttribute("msg", "商品修改成功");
        return "redirect:/admin/goods/list";
    }

    @GetMapping("/delete")
    public String delete(@RequestParam Integer id, RedirectAttributes redirectAttributes) {
        adminGoodsService.delete(id);
        redirectAttributes.addFlashAttribute("msg", "商品已删除");
        return "redirect:/admin/goods/list";
    }
}
