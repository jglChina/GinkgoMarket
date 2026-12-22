package uestc.ginkgomarket.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 我的收藏列表项
 */
@Data
public class FavoriteVO {

    /** 收藏记录 id */
    private Long id;

    private Long productId;

    /** 商品标题 */
    private String title;

    /** 商品封面 */
    private String coverImage;

    /** 商品价格 */
    private BigDecimal price;

    /** 商品当前状态：1-在售 2-已售出 3-已下架 等，前端可据此显示"已售出"标签 */
    private Integer status;

    /** 收藏时间 */
    private LocalDateTime favoriteTime;
}