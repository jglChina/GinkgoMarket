package uestc.ginkgomarket.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价返回对象，带评价人的昵称和头像（列表展示用）
 */
@Data
public class ReviewVO {

    private Long id;
    private Long orderId;
    private Long productId;

    /** 评价人 id */
    private Long fromUserId;

    /** 评价人昵称 / 头像（从 user 表补上） */
    private String fromNickname;
    private String fromAvatar;

    /** 评分 1~5 */
    private Integer rating;

    /** 评价内容 */
    private String content;

    private LocalDateTime createTime;
}
