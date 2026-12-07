package com.ch.ch11.service.admin;

import com.ch.ch11.entity.OrderBase;
import com.ch.ch11.entity.PageBean;
import com.ch.ch11.repository.before.OrderBaseMapper;
import com.ch.ch11.repository.before.OrderDetailMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 后台订单管理业务
 */
@Service
public class AdminOrderService {

    public static final int DEFAULT_PAGE_SIZE = 10;

    @Autowired
    private OrderBaseMapper orderBaseMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;

    /**
     * 分页查询订单，可按状态和关键字（订单号/收货人/用户）筛选
     */
    public PageBean<OrderBase> findPage(Integer status, String keyword,
                                        int pageNum, int pageSize) {
        if (pageSize < 1) {
            pageSize = DEFAULT_PAGE_SIZE;
        }
        int total = orderBaseMapper.countAdmin(status, keyword);
        PageBean<OrderBase> pageBean = new PageBean<>(pageNum, pageSize, total, null);
        pageBean.setList(orderBaseMapper.findAdminPage(
                status, keyword, pageBean.getOffset(), pageSize));
        return pageBean;
    }

    /**
     * 订单详情（含明细）
     */
    public OrderBase getDetail(Integer id) {
        OrderBase order = orderBaseMapper.findById(id);
        if (order != null) {
            order.setDetails(orderDetailMapper.findByOrderId(id));
        }
        return order;
    }

    /**
     * 发货：仅“待发货(0)”可操作，变为“已发货(1)”
     */
    public void ship(Integer id) {
        OrderBase order = orderBaseMapper.findById(id);
        if (order == null) {
            throw new IllegalStateException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new IllegalStateException("当前订单状态不能发货");
        }
        orderBaseMapper.updateStatusById(id, 1);
    }
}
