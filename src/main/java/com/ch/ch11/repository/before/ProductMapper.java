package com.ch.ch11.repository.before;

import com.ch.ch11.entity.Product;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品 Mapper
 */
public interface ProductMapper {

    /** 查询热门上架商品，limit 控制返回条数 */
    List<Product> findHot(@Param("limit") int limit);

    /** 查询最新上架商品 */
    List<Product> findNew(@Param("limit") int limit);

    /** 按分类/关键字分页查询上架商品 */
    List<Product> findByCondition(@Param("typeid") Integer typeid,
                                  @Param("keyword") String keyword,
                                  @Param("offset") int offset,
                                  @Param("size") int size);

    /** 按条件统计记录数（配合分页） */
    int countByCondition(@Param("typeid") Integer typeid,
                         @Param("keyword") String keyword);

    /** 根据编号查询商品详情 */
    Product findById(Integer id);

    /**
     * 扣减库存，带 stock >= num 条件防止超卖
     * @return 受影响行数，0 表示库存不足
     */
    int reduceStock(@Param("id") Integer id, @Param("num") Integer num);

    /**
     * 回补库存（取消订单时使用）
     */
    int addStock(@Param("id") Integer id, @Param("num") Integer num);
}
