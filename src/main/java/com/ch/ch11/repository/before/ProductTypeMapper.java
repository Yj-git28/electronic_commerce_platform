package com.ch.ch11.repository.before;

import com.ch.ch11.entity.ProductType;

import java.util.List;

/**
 * 商品分类 Mapper
 */
public interface ProductTypeMapper {

    /** 查询全部分类（导航栏使用） */
    List<ProductType> findAll();
}
