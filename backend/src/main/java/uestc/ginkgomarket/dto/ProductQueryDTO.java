package uestc.ginkgomarket.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品列表查询参数
 * GET 请求的参数来自 URL 问号后面，Spring 会把同名参数自动绑定到字段上
 */
@Data
public class ProductQueryDTO {

    /** 关键词，模糊匹配商品标题 */
    private String keyword;

    /** 分类 id，不传表示全部分类 */
    private Long categoryId;

    /** 商品状态：1-在售（默认） 2-已售出，其他值会被纠正为 1 */
    private Integer status;

    /** 卖家 id，用于卖家主页查看某人的在售商品 */
    private Long sellerId;

    /** 最低价（含） */
    private BigDecimal minPrice;

    /** 最高价（含） */
    private BigDecimal maxPrice;

    /** 排序方式：latest-最新发布（默认） priceAsc-价格升序 priceDesc-价格降序 */
    private String sort;

    /** 页码，从 1 开始。给默认值 1，前端不传也不报错 */
    private Integer pageNum = 1;

    /** 每页条数，默认 12 */
    private Integer pageSize = 12;
}