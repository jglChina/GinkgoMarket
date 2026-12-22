package uestc.ginkgomarket.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单返回对象
 */
@Data
public class OrderVO {

    private Long id;

    /** 订单号 */
    private String orderNo;

    private Long productId;

    /** 下单时的商品标题快照 */
    private String productTitle;

    /** 下单时的商品封面快照 */
    private String productCover;

    /** 成交金额快照 */
    private BigDecimal amount;

    private Long buyerId;
    private Long sellerId;

    /** 买家昵称（列表展示用） */
    private String buyerNickname;

    /** 卖家昵称（列表展示用） */
    private String sellerNickname;

    /** 状态：0-待卖家确认 1-待买家收货 2-已完成 3-已取消 */
    private Integer status;

    private String remark;
    private LocalDateTime createTime;

    /** 是否已评价（订单完成后买家评价过则为 true） */
    private Boolean reviewed;
}
