package com.ch.ch11.repository.before;

import com.ch.ch11.entity.ProductType;

import java.util.List;

/**
 * 商品分类 Mapper
 */
public interface ProductTypeMapper {

    /** 查询全部分类（导航栏使用） */
    List<ProductType> findAll();

    /** 根据编号查询分类 */
    ProductType findById(Integer id);

    /** 新增分类 */
    int insert(ProductType type);

    /** 修改分类 */
    int update(ProductType type);

    /** 删除分类 */
    int deleteById(Integer id);
}
