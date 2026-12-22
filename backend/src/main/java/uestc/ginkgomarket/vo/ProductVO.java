package uestc.ginkgomarket.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品列表返回对象
 */
@Data
public class ProductVO {

    private Long id;
    private String title;
    private String coverImage;
    private BigDecimal price;
    private BigDecimal originalPrice;

    private Long categoryId;
    /** 分类名称（从 category 表查出来补上的） */
    private String categoryName;

    private Long sellerId;
    /** 卖家昵称（从 user 表查出来补上的） */
    private String sellerNickname;

    private Integer itemCondition;
    private String tradeLocation;

    /** 商品状态：1-在售 2-已售出（列表可筛选已售出） */
    private Integer status;

    private Integer viewCount;
    private LocalDateTime createTime;
}