package uestc.ginkgomarket.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价实体，对应 review 表
 * 数据库唯一约束 uk_order 保证一个订单只能评价一次
 */
@Data
@TableName("review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单 id */
    private Long orderId;

    /** 商品 id */
    private Long productId;

    /** 评价人 id（买家） */
    private Long fromUserId;

    /** 被评价人 id（卖家） */
    private Long toUserId;

    /** 评分：1~5 */
    private Integer rating;

    /** 评价内容 */
    private String content;

    private LocalDateTime createTime;
}
