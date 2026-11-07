package com.ch.ch11.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 购物车实体，对应表 cart
 */
@Data
public class Cart {
    private Integer id;     // 购物车编号
    private Integer bid;    // 用户编号
    private Integer pid;    // 商品编号
    private Integer num;    // 购买数量

    // 关联的商品对象（MyBatis association 映射）
    private Product product;

    /**
     * 该行小计：商品单价 × 数量
     */
    public BigDecimal getSubtotal() {
        if (product == null || product.getPrice() == null || num == null) {
            return BigDecimal.ZERO;
        }
        return product.getPrice().multiply(BigDecimal.valueOf(num));
    }
}
