package uestc.ginkgomarket.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品详情返回对象
 * 在商品字段基础上，多了多张图片、分类、卖家信息
 */
@Data
public class ProductDetailVO {

    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String coverImage;
    private Integer itemCondition;
    private String tradeLocation;
    private Integer status;
    private Integer viewCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 分类 */
    private Long categoryId;
    private String categoryName;

    /** 卖家信息（只返回展示需要的字段，不返回手机号、邮箱、密码这些隐私） */
    private Long sellerId;
    private String sellerNickname;
    private String sellerAvatar;
    private Integer sellerCreditScore;

    /** 全部图片地址（按 sort 排好序） */
    private List<String> images;
}