package uestc.ginkgomarket.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 卖家公开主页信息（不包含手机号、邮箱、密码等隐私字段）
 */
@Data
public class SellerVO {

    private Long id;
    private String nickname;
    private String avatar;

    /** 信用分 */
    private Integer creditScore;

    /** 注册时间 */
    private LocalDateTime createTime;

    /** 在售商品数 */
    private Long onSaleCount;

    /** 收到的评价总数 */
    private Long reviewCount;

    /** 平均评分，保留一位小数 */
    private Double avgRating;

    /** 好评率（4星及以上占比），整数百分比 0~100 */
    private Integer goodRate;
}
