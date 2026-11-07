package com.ch.ch11.entity;

import lombok.Data;

/**
 * 商品分类实体，对应表 producttype
 */
@Data
public class ProductType {
    private Integer id;           // 分类编号
    private String typename;      // 分类名称
    private String description;   // 分类描述
}
