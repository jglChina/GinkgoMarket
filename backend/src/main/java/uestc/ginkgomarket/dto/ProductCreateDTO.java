package uestc.ginkgomarket.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 发布商品请求参数
 */
@Data
public class ProductCreateDTO {

    @NotBlank(message = "商品标题不能为空")
    @Size(max = 64, message = "标题最多 64 个字")
    private String title;

    @Size(max = 2000, message = "商品描述最多 2000 个字")
    private String description;

    /** @NotNull 用于对象类型；@DecimalMin 校验最小值为 0.01，防止 0 元或负数 */
    @NotNull(message = "售价不能为空")
    @DecimalMin(value = "0.01", message = "售价必须大于 0")
    private BigDecimal price;

    /** 原价选填，填了也不能小于 0.01 */
    @DecimalMin(value = "0.01", message = "原价必须大于 0")
    private BigDecimal originalPrice;

    @NotNull(message = "请选择商品分类")
    private Long categoryId;

    @NotNull(message = "请选择商品成色")
    @Min(value = 1, message = "成色取值不正确")
    @Max(value = 4, message = "成色取值不正确")
    private Integer itemCondition;

    @Size(max = 64, message = "交易地点最多 64 个字")
    private String tradeLocation;

    /** 图片地址列表，来自上传接口的返回值；第一张将作为封面 */
    @NotEmpty(message = "请至少上传一张商品图片")
    private List<String> imageUrls;
}