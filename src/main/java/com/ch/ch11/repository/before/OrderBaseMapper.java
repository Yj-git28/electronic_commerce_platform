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

    /* ---------------- 后台管理 ---------------- */

    /** 后台分页查询订单，可按状态与关键字（订单号/收货人/用户邮箱等）筛选 */
    List<OrderBase> findAdminPage(@Param("status") Integer status,
                                  @Param("keyword") String keyword,
                                  @Param("offset") int offset,
                                  @Param("size") int size);

    /** 后台按条件统计订单数 */
    int countAdmin(@Param("status") Integer status,
                   @Param("keyword") String keyword);

    /** 后台根据编号查询订单（不限用户） */
    OrderBase findById(Integer id);

    /** 后台修改订单状态 */
    int updateStatusById(@Param("id") Integer id, @Param("status") Integer status);

    /** 统计某用户的订单数（删除用户前校验） */
    int countByBid(Integer bid);
}
