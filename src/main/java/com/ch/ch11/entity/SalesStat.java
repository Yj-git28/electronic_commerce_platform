package com.ch.ch11.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销量统计结果，用于“按月统计”和“按商品类型统计”
 * label：月份（yyyy-MM）或分类名称
 */
@Data
public class SalesStat {
    private String label;              // 统计维度名称
    private Long quantity;             // 销售数量
    private BigDecimal amount;         // 销售金额
    private Integer percent;           // 占最大值的百分比（页面条形图使用）
}
