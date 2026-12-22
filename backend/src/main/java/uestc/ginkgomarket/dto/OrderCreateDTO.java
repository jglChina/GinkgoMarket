package uestc.ginkgomarket.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 下单请求参数
 */
@Data
public class OrderCreateDTO {

    @NotNull(message = "商品 id 不能为空")
    private Long productId;

    /** 买家留言，选填 */
    @Size(max = 255, message = "留言最多 255 个字")
    private String remark;
}
