package uestc.ginkgomarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.service.StatsService;
import uestc.ginkgomarket.vo.DashboardVO;

/**
 * 管理端-数据看板（需要登录且 role = ADMIN）
 */
@Tag(name = "13-管理端-数据看板")
@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    @Autowired
    private StatsService statsService;

    @Operation(summary = "数据看板（概览 + 近7日趋势 + 分类占比 + 订单状态分布）")
    @GetMapping("/dashboard")
    public Result<DashboardVO> dashboard(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(statsService.dashboard());
    }
}
