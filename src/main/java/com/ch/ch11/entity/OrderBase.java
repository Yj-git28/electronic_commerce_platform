package com.ch.ch11.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单主表实体，对应表 orderbase
 * status: 0待发货 1已发货 2已完成 3已取消
 */
@Data
public class OrderBase {
    private Integer id;                 // 订单编号
    private String ordernumber;         // 订单号
    private Integer bid;                // 下单用户编号
    private BigDecimal totalamount;     // 订单总金额
    private Integer status;             // 订单状态
    private LocalDateTime createtime;   // 下单时间
    private String receiver;            // 收货人
    private String phone;               // 收货电话
    private String address;             // 收货地址

    // 订单明细列表
    private List<OrderDetail> details;

    // 后台订单列表展示下单用户（关联 busertable，非表字段）
    private String buyerEmail;
    private String buyerName;
}
