package uestc.ginkgomarket.common;

import lombok.Data;

import java.util.List;

/**
 * 分页结果封装
 * 所有分页接口都返回这个结构，前端分页组件可以直接用
 */
@Data
public class PageResult<T> {

    /** 总记录数 */
    private long total;
    /** 当前页码 */
    private long pageNum;
    /** 每页条数 */
    private long pageSize;
    /** 当前页数据 */
    private List<T> records;

    public PageResult(long total, long pageNum, long pageSize, List<T> records) {
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.records = records;
    }
}