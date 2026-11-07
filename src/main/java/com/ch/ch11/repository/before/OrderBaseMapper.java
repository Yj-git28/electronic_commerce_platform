package com.ch.ch11.repository.before;

import com.ch.ch11.entity.OrderBase;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单主表 Mapper
 */
public interface OrderBaseMapper {

    /** 新增订单 */
    int insert(OrderBase order);

    /** 查询某用户的全部订单（按时间倒序） */
    List<OrderBase> findByBid(Integer bid);

    /** 根据编号查询订单（校验归属） */
    OrderBase findByIdAndBid(@Param("id") Integer id, @Param("bid") Integer bid);

    /** 修改订单状态（确认收货、取消等） */
    int updateStatus(@Param("id") Integer id,
                     @Param("bid") Integer bid,
                     @Param("status") Integer status);

    /** 删除订单 */
    int deleteByIdAndBid(@Param("id") Integer id, @Param("bid") Integer bid);
}
