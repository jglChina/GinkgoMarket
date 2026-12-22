package uestc.ginkgomarket.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 站内私信实体，对应 message 表（一行 = 一条消息）
 */
@Data
@TableName("message")
public class Message {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发送人 id */
    private Long fromUserId;

    /** 接收人 id */
    private Long toUserId;

    /** 关联商品 id（从哪个商品页发起的沟通，可为空） */
    private Long productId;

    /** 消息内容 */
    private String content;

    /** 是否已读：0-未读 1-已读 */
    private Integer isRead;

    /** 发送时间 */
    private LocalDateTime createTime;
}