package uestc.ginkgomarket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注册请求参数
 * DTO（Data Transfer Object）专门用来接收前端传参，不要直接用 User 实体接收请求，
 * 因为实体里有 id、role、deleted 等字段，前端乱传就能改权限
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度需为 3~20 位")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度需为 6~20 位")
    private String password;

    /** 昵称可以不填，不填时注册逻辑里用用户名兜底 */
    @Size(max = 20, message = "昵称最多 20 个字")
    private String nickname;
}