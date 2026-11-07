package com.ch.ch11.service.before;

import com.ch.ch11.entity.Cart;
import com.ch.ch11.entity.Product;
import com.ch.ch11.repository.before.CartMapper;
import com.ch.ch11.repository.before.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 购物车业务
 */
@Service
public class CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 查询用户购物车
     */
    public List<Cart> list(Integer bid) {
        return cartMapper.findByBid(bid);
    }

    /**
     * 加入购物车：已存在同商品则累加数量，否则新增
     */
    public void add(Integer bid, Integer pid, Integer num) {
        Product product = productMapper.findById(pid);
        if (product == null || product.getStatus() != 1) {
            throw new IllegalStateException("商品不存在或已下架");
        }
        if (num == null || num < 1) {
            num = 1;
        }
        Cart exist = cartMapper.findByBidAndPid(bid, pid);
        if (exist != null) {
            int newNum = exist.getNum() + num;
            if (newNum > product.getStock()) {
                throw new IllegalStateException("购物车数量超过商品库存");
            }
            cartMapper.addNum(exist.getId(), num);
        } else {
            if (num > product.getStock()) {
                throw new IllegalStateException("商品库存不足");
            }
            Cart cart = new Cart();
            cart.setBid(bid);
            cart.setPid(pid);
            cart.setNum(num);
            cartMapper.insert(cart);
        }
    }

    /**
     * 修改购物车商品数量
     */
    public void updateNum(Integer bid, Integer id, Integer num) {
        Cart cart = cartMapper.findByIdAndBid(id, bid);
        if (cart == null) {
            throw new IllegalStateException("购物车记录不存在");
        }
        if (num == null || num < 1) {
            throw new IllegalStateException("购买数量不合法");
        }
        if (num > cart.getProduct().getStock()) {
            throw new IllegalStateException("商品库存不足");
        }
        cartMapper.updateNum(id, num);
    }

    /**
     * 删除一条购物车记录
     */
    public void delete(Integer bid, Integer id) {
        cartMapper.deleteByIdAndBid(id, bid);
    }

    /**
     * 按编号集合查询（结算使用）
     */
    public List<Cart> findByIds(List<Integer> ids, Integer bid) {
        return cartMapper.findByIds(ids, bid);
    }
}
