package uestc.ginkgomarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.dto.MessageSendDTO;
import uestc.ginkgomarket.entity.Message;
import uestc.ginkgomarket.service.MessageService;
import uestc.ginkgomarket.vo.ConversationVO;

import java.util.List;

/**
 * 私信接口（需要登录）
 */
@Tag(name = "07-私信")
@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Operation(summary = "发送私信")
    @PostMapping("/send")
    public Result<Void> send(@RequestBody @Valid MessageSendDTO dto,
                             @RequestHeader(value = "Authorization", required = false) String authorization) {
        messageService.send(dto);
        return Result.ok();
    }

    @Operation(summary = "我的会话列表")
    @GetMapping("/conversations")
    public Result<List<ConversationVO>> conversations(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(messageService.conversations());
    }

    @Operation(summary = "和某人的聊天记录（同时标记为已读）")
    @GetMapping("/history/{userId}")
    public Result<List<Message>> history(@PathVariable Long userId,
                                         @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(messageService.history(userId));
    }
}