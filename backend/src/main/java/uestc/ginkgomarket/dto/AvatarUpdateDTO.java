package uestc.ginkgomarket.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 修改头像请求参数
 */
@Data
public class AvatarUpdateDTO {

    /** 头像地址，由上传图片接口返回，形如 /upload/xxx.png */
    @NotBlank(message = "头像地址不能为空")
    private String avatar;
}
