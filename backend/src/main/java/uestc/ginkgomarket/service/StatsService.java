package uestc.ginkgomarket.service;

import uestc.ginkgomarket.vo.DashboardVO;

/**
 * 数据统计业务接口
 */
public interface StatsService {

    /** 管理端数据看板：概览 + 近 7 日趋势 + 分类占比 + 订单状态分布 */
    DashboardVO dashboard();
}
