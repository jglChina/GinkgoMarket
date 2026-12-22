package uestc.ginkgomarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.service.ProductService;
import uestc.ginkgomarket.vo.AdminProductVO;

/**
 * 管理端-商品管理（需要登录且 role = ADMIN）
 * /api/admin/** 由 JwtInterceptor + AdminInterceptor 双重拦截
 */
@Tag(name = "10-管理端-商品")
@RestController
@RequestMapping("/api/admin/product")
public class AdminProductController {

    @Autowired
    private ProductService productService;

    @Operation(summary = "商品列表（status 可选：0-待审核 1-在售 2-已售出 3-已下架 4-驳回）")
    @GetMapping("/list")
    public Result<PageResult<AdminProductVO>> list(@RequestParam(required = false) Integer status,
                                                   @RequestParam(defaultValue = "1") Integer pageNum,
                                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                                   @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(productService.adminList(status, pageNum, pageSize));
    }

    @Operation(summary = "审核通过（待审核 0 → 在售 1）")
    @PostMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Long id,
                                @RequestHeader(value = "Authorization", required = false) String authorization) {
        productService.approve(id);
        return Result.ok();
    }

    @Operation(summary = "审核驳回（待审核 0 → 驳回 4）")
    @PostMapping("/reject/{id}")
    public Result<Void> reject(@PathVariable Long id,
                               @RequestHeader(value = "Authorization", required = false) String authorization) {
        productService.reject(id);
        return Result.ok();
    }
}
