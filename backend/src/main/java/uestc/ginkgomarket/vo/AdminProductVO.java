package uestc.ginkgomarket.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端商品列表项
 */
@Data
public class AdminProductVO {

    private Long id;
    private String title;
    private String description;
    private String coverImage;
    private BigDecimal price;
    private BigDecimal originalPrice;

    private Long categoryId;
    private String categoryName;

    private Long sellerId;
    private String sellerNickname;

    private Integer itemCondition;
    private String tradeLocation;

    /** 0-待审核 1-在售 2-已售出 3-已下架 4-审核驳回 */
    private Integer status;

    private Integer viewCount;
    private LocalDateTime createTime;
}
