package com.ch.ch11.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体，对应表 product
 */
@Data
public class Product {
    private Integer id;                 // 商品编号
    private String name;                // 商品名称
    private BigDecimal price;           // 销售价格
    private Integer stock;              // 库存数量
    private String image;               // 商品图片路径
    private String description;         // 商品描述
    private Integer typeid;             // 所属分类编号
    private Integer hot;                // 是否热门：1是 0否
    private Integer status;             // 上架状态：1上架 0下架
    private LocalDateTime createdate;   // 上架时间

    // 关联的分类对象（MyBatis association 映射）
    private ProductType type;
}
