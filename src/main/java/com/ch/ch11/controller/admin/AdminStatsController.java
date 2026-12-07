package com.ch.ch11.controller.admin;

import com.ch.ch11.entity.SalesStat;
import com.ch.ch11.service.admin.AdminStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;

/**
 * 后台销量统计：按月统计、按商品类型统计
 */
@Controller
@RequestMapping("/admin/stats")
public class AdminStatsController extends AdminBaseController {

    @Autowired
    private AdminStatsService adminStatsService;

    @GetMapping("/sales")
    public String sales(Model model) {
        List<SalesStat> monthStats = adminStatsService.salesByMonth();
        List<SalesStat> typeStats = adminStatsService.salesByType();
        fillPercent(monthStats);
        fillPercent(typeStats);
        model.addAttribute("monthStats", monthStats);
        model.addAttribute("typeStats", typeStats);
        model.addAttribute("monthTotalAmount", sumAmount(monthStats));
        model.addAttribute("monthTotalQuantity", sumQuantity(monthStats));
        return "admin/stats";
    }

    private BigDecimal sumAmount(List<SalesStat> stats) {
        BigDecimal total = BigDecimal.ZERO;
        for (SalesStat stat : stats) {
            if (stat.getAmount() != null) {
                total = total.add(stat.getAmount());
            }
        }
        return total;
    }

    private long sumQuantity(List<SalesStat> stats) {
        long total = 0;
        for (SalesStat stat : stats) {
            if (stat.getQuantity() != null) {
                total += stat.getQuantity();
            }
        }
        return total;
    }

    /**
     * 计算条形图宽度百分比（相对本组最大金额）
     */
    private void fillPercent(List<SalesStat> stats) {
        BigDecimal max = BigDecimal.ZERO;
        for (SalesStat stat : stats) {
            if (stat.getAmount() != null && stat.getAmount().compareTo(max) > 0) {
                max = stat.getAmount();
            }
        }
        for (SalesStat stat : stats) {
            if (stat.getAmount() == null || max.compareTo(BigDecimal.ZERO) == 0) {
                stat.setPercent(0);
            } else {
                stat.setPercent(stat.getAmount()
                        .multiply(BigDecimal.valueOf(100))
                        .divide(max, 0, java.math.RoundingMode.HALF_UP)
                        .intValue());
            }
        }
    }
}
