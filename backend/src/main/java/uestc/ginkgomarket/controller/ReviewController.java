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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.dto.ReviewCreateDTO;
import uestc.ginkgomarket.service.ReviewService;
import uestc.ginkgomarket.vo.ReviewVO;

/**
 * 评价接口
 */
@Tag(name = "09-评价")
@RestController
@RequestMapping("/api/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Operation(summary = "评价订单（买家评价卖家，订单完成后才能评）")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Valid ReviewCreateDTO dto,
                               @RequestHeader(value = "Authorization", required = false) String authorization) {
        reviewService.create(dto);
        return Result.ok();
    }

    @Operation(summary = "查询某订单的评价（没有则 data 为 null）")
    @GetMapping("/order/{orderId}")
    public Result<ReviewVO> getByOrder(@PathVariable Long orderId,
                                       @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(reviewService.getByOrder(orderId));
    }

    @Operation(summary = "某商品的评价列表（公开接口，分页）")
    @GetMapping("/product/{productId}")
    public Result<PageResult<ReviewVO>> listByProduct(@PathVariable Long productId,
                                                      @RequestParam(defaultValue = "1") Integer pageNum,
                                                      @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(reviewService.listByProduct(productId, pageNum, pageSize));
    }

    @Operation(summary = "某卖家收到的评价列表（公开接口，分页）")
    @GetMapping("/user/{sellerId}")
    public Result<PageResult<ReviewVO>> listBySeller(@PathVariable Long sellerId,
                                                     @RequestParam(defaultValue = "1") Integer pageNum,
                                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(reviewService.listBySeller(sellerId, pageNum, pageSize));
    }
}
