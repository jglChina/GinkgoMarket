package uestc.ginkgomarket.dto;

import lombok.Data;

/**
 * 管理端用户列表查询参数
 */
@Data
public class AdminUserQueryDTO {

    /** 关键词：同时匹配账号或昵称 */
    private String keyword;

    /** 状态筛选：1-正常 0-禁用，不传查全部 */
    private Integer status;

    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
