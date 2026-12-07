package com.ch.ch11.service.admin;

import com.ch.ch11.entity.Busertable;
import com.ch.ch11.entity.PageBean;
import com.ch.ch11.repository.before.BusertableMapper;
import com.ch.ch11.repository.before.CartMapper;
import com.ch.ch11.repository.before.OrderBaseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 后台用户管理业务
 */
@Service
public class AdminUserService {

    public static final int DEFAULT_PAGE_SIZE = 10;

    @Autowired
    private BusertableMapper busertableMapper;
    @Autowired
    private OrderBaseMapper orderBaseMapper;
    @Autowired
    private CartMapper cartMapper;

    public PageBean<Busertable> findPage(String keyword, int pageNum, int pageSize) {
        if (pageSize < 1) {
            pageSize = DEFAULT_PAGE_SIZE;
        }
        int total = busertableMapper.countAdmin(keyword);
        PageBean<Busertable> pageBean = new PageBean<>(pageNum, pageSize, total, null);
        pageBean.setList(busertableMapper.findAdminPage(
                keyword, pageBean.getOffset(), pageSize));
        return pageBean;
    }

    /**
     * 启用 / 禁用用户
     */
    public void changeStatus(Integer bid, int status) {
        if (busertableMapper.findById(bid) == null) {
            throw new IllegalStateException("用户不存在");
        }
        busertableMapper.updateStatus(bid, status);
    }

    /**
     * 删除用户：存在订单的用户不允许删除（保留交易记录），可改为禁用
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer bid) {
        if (busertableMapper.findById(bid) == null) {
            throw new IllegalStateException("用户不存在");
        }
        if (orderBaseMapper.countByBid(bid) > 0) {
            throw new IllegalStateException("该用户存在订单，无法删除，可改为禁用");
        }
        // 先清理购物车，避免外键约束阻止删除
        cartMapper.deleteByBid(bid);
        busertableMapper.deleteById(bid);
    }
}
