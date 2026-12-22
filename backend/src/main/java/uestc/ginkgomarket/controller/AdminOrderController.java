package uestc.ginkgomarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.service.OrderService;
import uestc.ginkgomarket.vo.OrderVO;

/**
 * 管理端-订单查询（需要登录且 role = ADMIN）
 */
@Tag(name = "12-管理端-订单")
@RestController
@RequestMapping("/api/admin/order")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @Operation(summary = "全平台订单列表（status、keyword 均可选，分页）")
    @GetMapping("/list")
    public Result<PageResult<OrderVO>> list(@RequestParam(required = false) Integer status,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(orderService.adminList(status, keyword, pageNum, pageSize));
    }
}
