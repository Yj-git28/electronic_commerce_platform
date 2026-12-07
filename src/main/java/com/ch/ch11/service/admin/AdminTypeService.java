package com.ch.ch11.service.admin;

import com.ch.ch11.entity.ProductType;
import com.ch.ch11.repository.before.ProductMapper;
import com.ch.ch11.repository.before.ProductTypeMapper;
import com.ch.ch11.util.MyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后台商品类型管理业务
 */
@Service
public class AdminTypeService {

    @Autowired
    private ProductTypeMapper productTypeMapper;
    @Autowired
    private ProductMapper productMapper;

    public List<ProductType> list() {
        return productTypeMapper.findAll();
    }

    public ProductType findById(Integer id) {
        return productTypeMapper.findById(id);
    }

    public void add(ProductType type) {
        validate(type);
        productTypeMapper.insert(type);
    }

    public void update(ProductType type) {
        if (type.getId() == null || productTypeMapper.findById(type.getId()) == null) {
            throw new IllegalStateException("商品类型不存在");
        }
        validate(type);
        productTypeMapper.update(type);
    }

    /**
     * 删除分类：分类下仍有商品时禁止删除
     */
    public void delete(Integer id) {
        if (productMapper.countByTypeid(id) > 0) {
            throw new IllegalStateException("该分类下还有商品，无法删除");
        }
        productTypeMapper.deleteById(id);
    }

    private void validate(ProductType type) {
        if (MyUtil.isEmpty(type.getTypename())) {
            throw new IllegalStateException("类型名称不能为空");
        }
    }
}
