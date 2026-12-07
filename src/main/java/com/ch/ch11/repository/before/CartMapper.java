package com.ch.ch11.repository.before;

import com.ch.ch11.entity.Cart;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车 Mapper
 */
public interface CartMapper {

    /** 查询某用户的全部购物车记录（关联商品） */
    List<Cart> findByBid(Integer bid);

    /** 查询某用户购物车中指定商品的记录 */
    Cart findByBidAndPid(@Param("bid") Integer bid, @Param("pid") Integer pid);

    /** 根据编号集合查询购物车记录（结算使用） */
    List<Cart> findByIds(@Param("ids") List<Integer> ids, @Param("bid") Integer bid);

    /** 根据编号查询单条购物车记录（校验归属） */
    Cart findByIdAndBid(@Param("id") Integer id, @Param("bid") Integer bid);

    /** 新增购物车记录 */
    int insert(Cart cart);

    /** 已存在同商品时累加数量 */
    int addNum(@Param("id") Integer id, @Param("num") Integer num);

    /** 修改购买数量 */
    int updateNum(@Param("id") Integer id, @Param("num") Integer num);

    /** 删除单条购物车记录 */
    int deleteByIdAndBid(@Param("id") Integer id, @Param("bid") Integer bid);

    /** 批量删除（下单成功后清理已结算商品） */
    int deleteByIds(@Param("ids") List<Integer> ids, @Param("bid") Integer bid);

    /** 清空某用户购物车 */
    int deleteByBid(Integer bid);

    /** 统计某商品在购物车中的记录数（删除商品前校验） */
    int countByPid(Integer pid);
}
