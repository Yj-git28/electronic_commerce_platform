package com.ch.ch11.service.admin;

import com.ch.ch11.entity.SalesStat;
import com.ch.ch11.repository.before.BusertableMapper;
import com.ch.ch11.repository.before.OrderBaseMapper;
import com.ch.ch11.repository.before.OrderDetailMapper;
import com.ch.ch11.repository.before.ProductMapper;
import com.ch.ch11.repository.before.ProductTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 后台统计业务：按月销量、按类型销量与首页概览
 */
@Service
public class AdminStatsService {

    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private ProductTypeMapper productTypeMapper;
    @Autowired
    private BusertableMapper busertableMapper;
    @Autowired
    private OrderBaseMapper orderBaseMapper;

    public List<SalesStat> salesByMonth() {
        return orderDetailMapper.salesByMonth();
    }

    public List<SalesStat> salesByType() {
        return orderDetailMapper.salesByType();
    }

    /**
     * 首页概览数据：商品、分类、用户、订单数量与累计销售额（不含已取消订单）
     */
    public StatsSummary summary() {
        StatsSummary summary = new StatsSummary();
        summary.setProductCount(productMapper.countAdmin(null, null));
        summary.setTypeCount(productTypeMapper.findAll().size());
        summary.setUserCount(busertableMapper.countAdmin(null));
        summary.setOrderCount(orderBaseMapper.countAdmin(null, null));
        BigDecimal totalSales = BigDecimal.ZERO;
        for (SalesStat stat : orderDetailMapper.salesByMonth()) {
            if (stat.getAmount() != null) {
                totalSales = totalSales.add(stat.getAmount());
            }
        }
        summary.setTotalSales(totalSales);
        return summary;
    }

    /**
     * 首页概览数据载体
     */
    public static class StatsSummary {
        private int productCount;
        private int typeCount;
        private int userCount;
        private int orderCount;
        private BigDecimal totalSales;

        public int getProductCount() {
            return productCount;
        }

        public void setProductCount(int productCount) {
            this.productCount = productCount;
        }

        public int getTypeCount() {
            return typeCount;
        }

        public void setTypeCount(int typeCount) {
            this.typeCount = typeCount;
        }

        public int getUserCount() {
            return userCount;
        }

        public void setUserCount(int userCount) {
            this.userCount = userCount;
        }

        public int getOrderCount() {
            return orderCount;
        }

        public void setOrderCount(int orderCount) {
            this.orderCount = orderCount;
        }

        public BigDecimal getTotalSales() {
            return totalSales;
        }

        public void setTotalSales(BigDecimal totalSales) {
            this.totalSales = totalSales;
        }
    }
}
