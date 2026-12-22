package uestc.ginkgomarket.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uestc.ginkgomarket.common.BusinessException;
import uestc.ginkgomarket.dto.MessageSendDTO;
import uestc.ginkgomarket.entity.Message;
import uestc.ginkgomarket.entity.User;
import uestc.ginkgomarket.mapper.MessageMapper;
import uestc.ginkgomarket.mapper.UserMapper;
import uestc.ginkgomarket.service.MessageService;
import uestc.ginkgomarket.util.UserContext;
import uestc.ginkgomarket.vo.ConversationVO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 私信业务实现
 */
@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void send(MessageSendDTO dto) {
        Long me = UserContext.getUserId();

        if (dto.getToUserId().equals(me)) {
            throw new BusinessException("不能给自己发消息");
        }

        User receiver = userMapper.selectById(dto.getToUserId());
        if (receiver == null) {
            throw new BusinessException("接收人不存在");
        }

        Message message = new Message();
        message.setFromUserId(me);
        message.setToUserId(dto.getToUserId());
        message.setProductId(dto.getProductId());
        message.setContent(dto.getContent());
        // isRead 不赋值，由数据库默认值 0（未读）填充
        messageMapper.insert(message);
    }

    @Override
    public List<ConversationVO> conversations() {
        Long me = UserContext.getUserId();

        // 查出所有"和我有关"的消息（我发的 + 发给我的），按时间倒序
        //    .and(w -> w.eq(...).or().eq(...)) 生成：AND (from_user_id = ? OR to_user_id = ?)
        //    加 and() 是为了给这两个 OR 条件套一层括号，避免污染外面的条件
        List<Message> all = messageMapper.selectList(
                new LambdaQueryWrapper<Message>()
                        .and(w -> w.eq(Message::getFromUserId, me)
                                .or()
                                .eq(Message::getToUserId, me))
                        .orderByDesc(Message::getCreateTime)
        );

        if (CollUtil.isEmpty(all)) {
            return new ArrayList<>();
        }

        // 在内存里按"对方是谁"分组
        //    因为 all 已经按时间倒序，所以每个对方第一次出现的那条就是最新一条
        Map<Long, Message> latestByOther = new LinkedHashMap<>();   // 对方id → 最新一条消息
        Map<Long, Integer> unreadByOther = new HashMap<>();         // 对方id → 未读条数

        for (Message m : all) {
            // 这条消息的"对方"：我发的就是接收人，别人发我的就是发送人
            Long otherId = m.getFromUserId().equals(me) ? m.getToUserId() : m.getFromUserId();

            // putIfAbsent：key 不存在才放进去 → 保留第一次出现（即最新）的那条
            latestByOther.putIfAbsent(otherId, m);

            // 别人发给我的、且未读 → 计数 +1
            if (m.getToUserId().equals(me) && m.getIsRead() == 0) {
                unreadByOther.merge(otherId, 1, Integer::sum);
            }
        }

        Set<Long> userIds = latestByOther.keySet();
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        List<ConversationVO> result = new ArrayList<>();
        for (Map.Entry<Long, Message> entry : latestByOther.entrySet()) {
            Long otherId = entry.getKey();
            Message last = entry.getValue();
            User user = userMap.get(otherId);

            ConversationVO vo = new ConversationVO();
            vo.setUserId(otherId);
            vo.setNickname(user == null ? "已注销用户" : user.getNickname());
            vo.setAvatar(user == null ? null : user.getAvatar());
            vo.setLastContent(last.getContent());
            vo.setLastTime(last.getCreateTime());
            vo.setUnreadCount(unreadByOther.getOrDefault(otherId, 0));
            vo.setProductId(last.getProductId());
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<Message> history(Long otherUserId) {
        Long me = UserContext.getUserId();

        // 查两个人之间的全部消息（两个方向都要），按时间正序
        //    两个 .and() 嵌套是为了精确表达 ((from=me AND to=other) OR (from=other AND to=me))
        List<Message> list = messageMapper.selectList(
                new LambdaQueryWrapper<Message>()
                        .and(w -> w
                                .and(a -> a.eq(Message::getFromUserId, me)
                                        .eq(Message::getToUserId, otherUserId))
                                .or(b -> b.eq(Message::getFromUserId, otherUserId)
                                        .eq(Message::getToUserId, me)))
                        .orderByAsc(Message::getCreateTime)
        );

        // 打开聊天记录 = 已读：把对方发给我的未读消息全部改成已读
        messageMapper.update(null, new LambdaUpdateWrapper<Message>()
                .eq(Message::getToUserId, me)
                .eq(Message::getFromUserId, otherUserId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1));

        // 返回列表（把刚才改成已读的状态也同步一下，避免前端拿到旧值）
        list.forEach(m -> {
            if (m.getToUserId().equals(me)) {
                m.setIsRead(1);
            }
        });
        return list;
    }
}