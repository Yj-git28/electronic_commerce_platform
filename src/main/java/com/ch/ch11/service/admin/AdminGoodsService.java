package com.ch.ch11.service.admin;

import com.ch.ch11.entity.PageBean;
import com.ch.ch11.entity.Product;
import com.ch.ch11.entity.ProductType;
import com.ch.ch11.repository.before.CartMapper;
import com.ch.ch11.repository.before.ProductMapper;
import com.ch.ch11.repository.before.ProductTypeMapper;
import com.ch.ch11.util.MyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 后台商品管理业务
 */
@Service
public class AdminGoodsService {

    public static final int DEFAULT_PAGE_SIZE = 10;

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private ProductTypeMapper productTypeMapper;
    @Autowired
    private CartMapper cartMapper;

    public PageBean<Product> findPage(String keyword, Integer typeid,
                                      int pageNum, int pageSize) {
        if (pageSize < 1) {
            pageSize = DEFAULT_PAGE_SIZE;
        }
        int total = productMapper.countAdmin(keyword, typeid);
        PageBean<Product> pageBean = new PageBean<>(pageNum, pageSize, total, null);
        pageBean.setList(productMapper.findAdminPage(
                keyword, typeid, pageBean.getOffset(), pageSize));
        return pageBean;
    }

    public List<ProductType> listTypes() {
        return productTypeMapper.findAll();
    }

    public Product findById(Integer id) {
        return productMapper.findById(id);
    }

    /**
     * 新增商品
     */
    public void add(Product product) {
        validate(product);
        product.setCreatedate(LocalDateTime.now());
        productMapper.insert(product);
    }

    /**
     * 修改商品
     */
    public void update(Product product) {
        if (product.getId() == null || productMapper.findById(product.getId()) == null) {
            throw new IllegalStateException("商品不存在");
        }
        validate(product);
        productMapper.update(product);
    }

    /**
     * 删除商品：被购物车引用的商品不允许删除，避免破坏用户购物车数据
     */
    public void delete(Integer id) {
        if (cartMapper.countByPid(id) > 0) {
            throw new IllegalStateException("该商品已被用户加入购物车，无法删除，可改为下架");
        }
        productMapper.deleteById(id);
    }

    /**
     * 表单校验与默认值处理
     */
    private void validate(Product product) {
        if (MyUtil.isEmpty(product.getName())) {
            throw new IllegalStateException("商品名称不能为空");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("商品价格不能为空且不能为负数");
        }
        if (product.getStock() == null || product.getStock() < 0) {
            throw new IllegalStateException("库存不能为空且不能为负数");
        }
        if (product.getTypeid() == null) {
            throw new IllegalStateException("请选择商品类型");
        }
        if (product.getHot() == null) {
            product.setHot(0);
        }
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        if (MyUtil.isEmpty(product.getImage())) {
            product.setImage("");
        }
    }
}
