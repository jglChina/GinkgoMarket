package uestc.ginkgomarket.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端用户列表项（不含密码等敏感字段）
 */
@Data
public class AdminUserVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;

    /** 角色：USER / ADMIN */
    private String role;

    /** 状态：1-正常 0-禁用 */
    private Integer status;

    /** 信用分 */
    private Integer creditScore;

    private LocalDateTime createTime;
}
