package uestc.ginkgomarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.dto.OrderCreateDTO;
import uestc.ginkgomarket.dto.OrderQueryDTO;
import uestc.ginkgomarket.service.OrderService;
import uestc.ginkgomarket.vo.OrderVO;

/**
 * 订单接口（需要登录）
 */
@Tag(name = "08-订单")
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 下面各方法里的 authorization 参数只是为了让 Knife4j 显示请求头输入框（拦截器已经校验过了）
     */
    @Operation(summary = "下单（购买商品）")
    @PostMapping("/create")
    public Result<OrderVO> create(@RequestBody @Valid OrderCreateDTO dto,
                                  @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(orderService.create(dto));
    }

    @Operation(summary = "卖家确认订单（状态 0 → 1）")
    @PostMapping("/confirm/{id}")
    public Result<Void> confirm(@PathVariable Long id,
                                @RequestHeader(value = "Authorization", required = false) String authorization) {
        orderService.confirm(id);
        return Result.ok();
    }

    @Operation(summary = "买家确认收货（状态 1 → 2，交易完成）")
    @PostMapping("/receive/{id}")
    public Result<Void> receive(@PathVariable Long id,
                                @RequestHeader(value = "Authorization", required = false) String authorization) {
        orderService.receive(id);
        return Result.ok();
    }

    @Operation(summary = "取消订单（状态 0 → 3，商品恢复在售）")
    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id,
                               @RequestHeader(value = "Authorization", required = false) String authorization) {
        orderService.cancel(id);
        return Result.ok();
    }

    @Operation(summary = "我的订单列表（role=buy 我买到的 / role=sell 我卖出的，支持 status 筛选）")
    @GetMapping("/list")
    public Result<PageResult<OrderVO>> list(OrderQueryDTO dto,
                                            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(orderService.myList(dto));
    }

    @Operation(summary = "订单详情（仅买卖双方可看）")
    @GetMapping("/detail/{id}")
    public Result<OrderVO> detail(@PathVariable Long id,
                                  @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(orderService.detail(id));
    }
}
