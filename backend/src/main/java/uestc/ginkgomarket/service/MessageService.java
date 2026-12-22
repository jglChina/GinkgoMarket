package uestc.ginkgomarket.service;

import uestc.ginkgomarket.dto.MessageSendDTO;
import uestc.ginkgomarket.entity.Message;
import uestc.ginkgomarket.vo.ConversationVO;

import java.util.List;

/**
 * 私信业务接口
 */
public interface MessageService {

    void send(MessageSendDTO dto);

    List<ConversationVO> conversations();

    /** 和某人的聊天记录，并标记对方发来的消息为已读 */
    List<Message> history(Long otherUserId);
}