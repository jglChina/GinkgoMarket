package uestc.ginkgomarket.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会话列表项：一个聊天对象 + 最后一条消息 + 未读数
 */
@Data
public class ConversationVO {

    /** 对方用户 id */
    private Long userId;

    /** 对方昵称 / 头像 */
    private String nickname;
    private String avatar;

    /** 最后一条消息内容 */
    private String lastContent;

    /** 最后一条消息时间 */
    private LocalDateTime lastTime;

    /** 我未读的消息条数 */
    private Integer unreadCount;

    /** 最后一条消息关联的商品 id（前端可显示"关于：xxx商品"） */
    private Long productId;
}