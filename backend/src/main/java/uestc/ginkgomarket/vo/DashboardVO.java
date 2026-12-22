package uestc.ginkgomarket.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 管理端数据看板返回结构
 */
@Data
public class DashboardVO {

    // ===== 概览数字卡片 =====
    /** 用户总数 */
    private Long userCount;
    /** 商品总数（未删除） */
    private Long productCount;
    /** 在售商品数 */
    private Long onSaleCount;
    /** 订单总数 */
    private Long orderCount;
    /** 已完成订单成交总额 */
    private BigDecimal completedAmount;

    // ===== 近 7 日趋势（数组长度均为 7，下标一一对应） =====
    /** 日期，格式 MM-dd，从 7 天前到今天 */
    private List<String> dates;
    /** 每天新增商品数 */
    private List<Long> productCounts;
    /** 每天新增订单数 */
    private List<Long> orderCounts;
    /** 每天新增用户数 */
    private List<Long> userCounts;

    // ===== 饼图数据 =====
    /** 各分类商品数量 */
    private List<NameValueVO> categoryStats;
    /** 各订单状态数量 */
    private List<NameValueVO> orderStatusStats;
}
