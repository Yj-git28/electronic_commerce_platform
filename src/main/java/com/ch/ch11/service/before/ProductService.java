package com.ch.ch11.service.before;

import com.ch.ch11.entity.PageBean;
import com.ch.ch11.entity.Product;
import com.ch.ch11.entity.ProductType;
import com.ch.ch11.repository.before.ProductMapper;
import com.ch.ch11.repository.before.ProductTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品与分类业务
 */
@Service
public class ProductService {

    /** 商品列表默认每页条数 */
    public static final int DEFAULT_PAGE_SIZE = 8;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductTypeMapper productTypeMapper;

    public List<ProductType> listTypes() {
        return productTypeMapper.findAll();
    }

    public List<Product> listHot(int limit) {
        return productMapper.findHot(limit);
    }

    public List<Product> listNew(int limit) {
        return productMapper.findNew(limit);
    }

    /**
     * 按分类/关键字分页查询
     */
    public PageBean<Product> findPage(Integer typeid, String keyword,
                                      int pageNum, int pageSize) {
        if (pageSize < 1) {
            pageSize = DEFAULT_PAGE_SIZE;
        }
        int total = productMapper.countByCondition(typeid, keyword);
        PageBean<Product> pageBean = new PageBean<>(pageNum, pageSize, total, null);
        List<Product> products = productMapper.findByCondition(
                typeid, keyword, pageBean.getOffset(), pageSize);
        pageBean.setList(products);
        return pageBean;
    }

    public Product findById(Integer id) {
        return productMapper.findById(id);
    }
}
