package com.ch.ch11.controller.before;

import com.ch.ch11.entity.PageBean;
import com.ch.ch11.entity.Product;
import com.ch.ch11.service.before.ProductService;
import com.ch.ch11.util.MyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 商品浏览：首页、分类/搜索列表、商品详情
 * 不继承 BeforeBaseController，游客可以直接浏览
 */
@Controller
@RequestMapping("/before")
public class GoodsController {

    @Autowired
    private ProductService productService;

    /**
     * 商城首页：热门商品 + 新品推荐
     */
    @GetMapping({"/index", "/"})
    public String index(Model model) {
        model.addAttribute("hotProducts", productService.listHot(5));
        model.addAttribute("newProducts", productService.listNew(8));
        return "before/index";
    }

    /**
     * 商品列表：按分类筛选、关键字搜索、分页
     */
    @GetMapping("/list")
    public String list(@RequestParam(required = false) Integer typeid,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") String page,
                       Model model) {
        int pageNum = MyUtil.toInt(page, 1);
        PageBean<Product> pageBean = productService.findPage(
                typeid, keyword, pageNum, ProductService.DEFAULT_PAGE_SIZE);
        model.addAttribute("pageBean", pageBean);
        model.addAttribute("typeid", typeid);
        model.addAttribute("keyword", keyword);
        // 解析当前分类名称，供面包屑展示
        if (typeid != null) {
            productService.listTypes().stream()
                    .filter(t -> t.getId().equals(typeid))
                    .findFirst()
                    .ifPresent(t -> model.addAttribute("currentTypeName", t.getTypename()));
        }
        return "before/list";
    }

    /**
     * 商品详情
     */
    @GetMapping("/detail")
    public String detail(@RequestParam Integer id, Model model) {
        Product product = productService.findById(id);
        if (product == null) {
            return "redirect:/before/index";
        }
        model.addAttribute("product", product);
        return "before/detail";
    }
}
