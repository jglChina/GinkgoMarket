package uestc.ginkgomarket.vo;

import lombok.Data;

/**
 * 登录返回结构
 * 前端拿到 token 存起来，之后每个请求在请求头里带上它
 * 注意：这里故意不放 password 字段，返回给前端的东西永远只挑需要的
 */
@Data
public class LoginVO {

    /** 凭证，前端存到 localStorage 或 pinia */
    private String token;

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String role;
}