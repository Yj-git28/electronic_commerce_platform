package com.ch.ch11.service.before;

import com.ch.ch11.entity.Cart;
import com.ch.ch11.entity.OrderBase;
import com.ch.ch11.entity.OrderDetail;
import com.ch.ch11.entity.Product;
import com.ch.ch11.repository.before.CartMapper;
import com.ch.ch11.repository.before.OrderBaseMapper;
import com.ch.ch11.repository.before.OrderDetailMapper;
import com.ch.ch11.repository.before.ProductMapper;
import com.ch.ch11.util.MyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单业务：下单、查询、确认收货、取消、删除
 */
@Service
public class OrderService {

    @Autowired
    private OrderBaseMapper orderBaseMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private ProductMapper productMapper;

    /**
     * 创建订单（购物车结算 / 直接购买统一入口）
     * 整个过程在一个事务内：库存校验与扣减、订单与明细落库、清理购物车
     *
     * @param cartIds  购物车结算时传入的购物车记录编号；直接购买传 null
     * @param buyPid   直接购买时的商品编号
     * @param buyNum   直接购买时的购买数量
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderBase createOrder(Integer bid, List<Integer> cartIds,
                                 Integer buyPid, Integer buyNum,
                                 String receiver, String phone, String address) {
        // 1. 组装待结算商品
        boolean fromCart = cartIds != null && !cartIds.isEmpty();
        List<Cart> carts;
        if (fromCart) {
            carts = cartMapper.findByIds(cartIds, bid);
            if (carts.isEmpty()) {
                throw new IllegalStateException("请选择要结算的商品");
            }
        } else {
            if (buyPid == null) {
                throw new IllegalStateException("商品信息缺失");
            }
            if (buyNum == null || buyNum < 1) {
                buyNum = 1;
            }
            Product product = productMapper.findById(buyPid);
            if (product == null || product.getStatus() != 1) {
                throw new IllegalStateException("商品不存在或已下架");
            }
            Cart cart = new Cart();
            cart.setBid(bid);
            cart.setPid(buyPid);
            cart.setNum(buyNum);
            cart.setProduct(product);
            carts = new ArrayList<>();
            carts.add(cart);
        }

        // 2. 校验并扣减库存，同时累计总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Cart cart : carts) {
            Product product = cart.getProduct();
            if (product == null || product.getStatus() != 1) {
                throw new IllegalStateException("商品已下架，无法下单");
            }
            if (cart.getNum() > product.getStock()) {
                throw new IllegalStateException("商品【" + product.getName() + "】库存不足");
            }
            int rows = productMapper.reduceStock(product.getId(), cart.getNum());
            if (rows == 0) {
                throw new IllegalStateException("商品【" + product.getName() + "】库存不足");
            }
            totalAmount = totalAmount.add(
                    product.getPrice().multiply(BigDecimal.valueOf(cart.getNum())));
        }

        // 3. 保存订单主表
        OrderBase order = new OrderBase();
        order.setOrdernumber(MyUtil.generateOrderNumber());
        order.setBid(bid);
        order.setTotalamount(totalAmount);
        order.setStatus(0);
        order.setCreatetime(LocalDateTime.now());
        order.setReceiver(receiver);
        order.setPhone(phone);
        order.setAddress(address);
        orderBaseMapper.insert(order);

        // 4. 保存订单明细（冗余商品名称、单价、图片快照）
        List<OrderDetail> details = new ArrayList<>();
        for (Cart cart : carts) {
            Product product = cart.getProduct();
            OrderDetail detail = new OrderDetail();
            detail.setOrderid(order.getId());
            detail.setPid(product.getId());
            detail.setGoodsname(product.getName());
            detail.setPrice(product.getPrice());
            detail.setNum(cart.getNum());
            detail.setImage(product.getImage());
            orderDetailMapper.insert(detail);
            details.add(detail);
        }
        order.setDetails(details);

        // 5. 购物车结算成功后，清理已结算的购物车记录
        if (fromCart) {
            cartMapper.deleteByIds(cartIds, bid);
        }
        return order;
    }

    /**
     * 当前用户的全部订单（同时填充每个订单的明细）
     */
    public List<OrderBase> listOrders(Integer bid) {
        List<OrderBase> orders = orderBaseMapper.findByBid(bid);
        for (OrderBase order : orders) {
            order.setDetails(orderDetailMapper.findByOrderId(order.getId()));
        }
        return orders;
    }

    /**
     * 查询订单详情（含明细），不属于当前用户则返回 null
     */
    public OrderBase getOrderDetail(Integer id, Integer bid) {
        OrderBase order = orderBaseMapper.findByIdAndBid(id, bid);
        if (order != null) {
            order.setDetails(orderDetailMapper.findByOrderId(id));
        }
        return order;
    }

    /**
     * 确认收货：仅“已发货(1)”可操作，变为“已完成(2)”
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceipt(Integer id, Integer bid) {
        OrderBase order = orderBaseMapper.findByIdAndBid(id, bid);
        if (order == null) {
            throw new IllegalStateException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new IllegalStateException("当前订单状态不能确认收货");
        }
        orderBaseMapper.updateStatus(id, bid, 2);
    }

    /**
     * 取消订单：仅“待发货(0)”可取消，取消后回补库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Integer id, Integer bid) {
        OrderBase order = orderBaseMapper.findByIdAndBid(id, bid);
        if (order == null) {
            throw new IllegalStateException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new IllegalStateException("当前订单状态不能取消");
        }
        List<OrderDetail> details = orderDetailMapper.findByOrderId(id);
        for (OrderDetail detail : details) {
            if (detail.getPid() != null) {
                productMapper.addStock(detail.getPid(), detail.getNum());
            }
        }
        orderBaseMapper.updateStatus(id, bid, 3);
    }

    /**
     * 删除订单：仅终态（已完成2 / 已取消3）允许删除，先删明细再删主表
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Integer id, Integer bid) {
        OrderBase order = orderBaseMapper.findByIdAndBid(id, bid);
        if (order == null) {
            throw new IllegalStateException("订单不存在");
        }
        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw new IllegalStateException("请先完成或取消订单后再删除");
        }
        orderDetailMapper.deleteByOrderId(id);
        orderBaseMapper.deleteByIdAndBid(id, bid);
    }
}
