package com.ch.ch11.controller.admin;

import com.ch.ch11.entity.ProductType;
import com.ch.ch11.service.admin.AdminTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 后台商品类型管理：列表、新增、修改、删除
 */
@Controller
@RequestMapping("/admin/type")
public class AdminTypeController extends AdminBaseController {

    @Autowired
    private AdminTypeService adminTypeService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("types", adminTypeService.list());
        return "admin/typeList";
    }

    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("type", new ProductType());
        return "admin/typeForm";
    }

    @PostMapping("/add")
    public String add(ProductType type, RedirectAttributes redirectAttributes) {
        adminTypeService.add(type);
        redirectAttributes.addFlashAttribute("msg", "类型添加成功");
        return "redirect:/admin/type/list";
    }

    @GetMapping("/edit")
    public String editPage(@RequestParam Integer id, Model model) {
        ProductType type = adminTypeService.findById(id);
        if (type == null) {
            return "redirect:/admin/type/list";
        }
        model.addAttribute("type", type);
        return "admin/typeForm";
    }

    @PostMapping("/edit")
    public String edit(ProductType type, RedirectAttributes redirectAttributes) {
        adminTypeService.update(type);
        redirectAttributes.addFlashAttribute("msg", "类型修改成功");
        return "redirect:/admin/type/list";
    }

    @GetMapping("/delete")
    public String delete(@RequestParam Integer id, RedirectAttributes redirectAttributes) {
        adminTypeService.delete(id);
        redirectAttributes.addFlashAttribute("msg", "类型已删除");
        return "redirect:/admin/type/list";
    }
}
