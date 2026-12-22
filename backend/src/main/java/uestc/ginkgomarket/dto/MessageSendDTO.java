package uestc.ginkgomarket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发送私信请求参数
 */
@Data
public class MessageSendDTO {

    @NotNull(message = "接收人不能为空")
    private Long toUserId;

    /** 关联商品，选填 */
    private Long productId;

    @NotBlank(message = "消息内容不能为空")
    @Size(max = 500, message = "消息最多 500 个字")
    private String content;
}