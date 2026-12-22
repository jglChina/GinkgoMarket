package uestc.ginkgomarket.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发表评价请求参数
 */
@Data
public class ReviewCreateDTO {

    @NotNull(message = "订单 id 不能为空")
    private Long orderId;

    @NotNull(message = "请打分")
    @Min(value = 1, message = "评分最低 1 星")
    @Max(value = 5, message = "评分最高 5 星")
    private Integer rating;

    @Size(max = 500, message = "评价最多 500 个字")
    private String content;
}
