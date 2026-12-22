package uestc.ginkgomarket.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体，对应 orders 表（表名用复数 orders，因为 order 是 SQL 关键字）
 */
@Data
@TableName("orders")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号，给用户看的业务编号 */
    private String orderNo;

    /** 商品 id */
    private Long productId;

    /** 买家 id */
    private Long buyerId;

    /** 卖家 id */
    private Long sellerId;

    /** 下单时的商品标题（快照：商品以后改名，订单仍显示当时的标题） */
    private String productTitle;

    /** 下单时的商品封面（快照） */
    private String productCover;

    /** 成交金额（快照） */
    private BigDecimal amount;

    /** 状态：0-待卖家确认 1-待买家收货 2-已完成 3-已取消 */
    private Integer status;

    /** 买家留言 */
    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
