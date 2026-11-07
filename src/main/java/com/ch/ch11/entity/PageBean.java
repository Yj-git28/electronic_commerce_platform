package com.ch.ch11.entity;

import lombok.Data;

import java.util.List;

/**
 * 通用分页对象
 *
 * @param <T> 列表元素类型
 */
@Data
public class PageBean<T> {
    private int pageNum;        // 当前页码，从1开始
    private int pageSize;       // 每页条数
    private long total;         // 总记录数
    private int pages;          // 总页数
    private List<T> list;       // 当前页数据

    // 导航页码（最多显示10个页码）
    private List<Integer> navigatePages;
    // 是否有上一页/下一页
    private boolean hasPrevious;
    private boolean hasNext;

    public PageBean(int pageNum, int pageSize, long total, List<T> list) {
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1) {
            pageSize = 8;
        }
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.list = list;
        this.pages = (int) Math.ceil(total * 1.0 / pageSize);
        this.hasPrevious = pageNum > 1;
        this.hasNext = pageNum < pages;

        // 计算页码导航窗口
        int start = Math.max(1, pageNum - 4);
        int end = Math.min(pages, start + 9);
        start = Math.max(1, end - 9);
        this.navigatePages = new java.util.ArrayList<>();
        for (int i = start; i <= end; i++) {
            navigatePages.add(i);
        }
    }

    /**
     * MyBatis LIMIT 的偏移量
     */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
