package uestc.ginkgomarket.dto;

import lombok.Data;

/**
 * 订单列表查询参数
 */
@Data
public class OrderQueryDTO {

    /** 角色：buy-我买到的（默认） sell-我卖出的 */
    private String role = "buy";

    /** 状态过滤：可选，不传表示全部状态 */
    private Integer status;

    /** 页码，从 1 开始 */
    private Integer pageNum = 1;

    /** 每页条数，默认 10 */
    private Integer pageSize = 10;
}
