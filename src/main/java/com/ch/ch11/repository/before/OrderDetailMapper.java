package com.ch.ch11.repository.before;

import com.ch.ch11.entity.OrderDetail;

import java.util.List;

/**
 * 订单明细 Mapper
 */
public interface OrderDetailMapper {

    /** 新增一条明细 */
    int insert(OrderDetail detail);

    /** 根据订单编号查询全部明细 */
    List<OrderDetail> findByOrderId(Integer orderid);

    /** 根据订单编号删除全部明细（删除订单前级联清理） */
    int deleteByOrderId(Integer orderid);
}
