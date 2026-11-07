package com.ch.ch11.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单明细实体，对应表 orderdetail
 */
@Data
public class OrderDetail {
    private Integer id;         // 明细编号
    private Integer orderid;    // 订单编号
    private Integer pid;        // 商品编号
    private String goodsname;   // 商品名称快照
    private BigDecimal price;   // 成交单价快照
    private Integer num;        // 购买数量
    private String image;       // 商品图片快照

    // 小计金额（price * num），模板中直接计算也可，这里提供便捷方法
    public BigDecimal getSubtotal() {
        if (price == null || num == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(num));
    }
}
