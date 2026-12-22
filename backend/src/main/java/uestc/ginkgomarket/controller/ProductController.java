package uestc.ginkgomarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.dto.ProductCreateDTO;
import uestc.ginkgomarket.dto.ProductQueryDTO;
import uestc.ginkgomarket.service.ProductService;
import uestc.ginkgomarket.vo.ProductDetailVO;
import uestc.ginkgomarket.vo.ProductVO;

/**
 * 商品接口
 */
@Tag(name = "05-商品")
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * authorization 参数只为了让 Knife4j 显示请求头，拦截器已经校验过
     */
    @Operation(summary = "发布商品（需要登录）")
    @PostMapping("/create")
    public Result<Long> create(@RequestBody @Valid ProductCreateDTO dto,
                               @RequestHeader(value = "Authorization", required = false) String authorization) {
        // 返回新商品的 id，前端可以拿它跳转到详情页
        return Result.ok(productService.create(dto));
    }
    @Operation(summary = "商品列表（分页、分类、搜索、价格区间、排序，公开接口）")
    @GetMapping("/list")
    public Result<PageResult<ProductVO>> list(ProductQueryDTO dto) {
        // GET 请求没有 @RequestBody：参数来自 URL 的 ?key=value，Spring 自动绑定到 dto 上
        return Result.ok(productService.pageQuery(dto));
    }

    @Operation(summary = "商品详情（公开接口，无需登录）")
    @GetMapping("/detail/{id}")
    public Result<ProductDetailVO> detail(@PathVariable Long id) {
        return Result.ok(productService.detail(id));
    }

    @Operation(summary = "我的商品列表（需要登录，可按状态筛选）")
    @GetMapping("/my")
    public Result<PageResult<ProductVO>> myList(@RequestParam(required = false) Integer status,
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "12") Integer pageSize,
                                               @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(productService.myList(status, pageNum, pageSize));
    }

    @Operation(summary = "下架自己的商品（待审核/在售 → 已下架）")
    @PostMapping("/offline/{id}")
    public Result<Void> offline(@PathVariable Long id,
                                @RequestHeader(value = "Authorization", required = false) String authorization) {
        productService.offline(id);
        return Result.ok();
    }

    @Operation(summary = "重新上架已下架商品（已下架 → 在售）")
    @PostMapping("/online/{id}")
    public Result<Void> online(@PathVariable Long id,
                               @RequestHeader(value = "Authorization", required = false) String authorization) {
        productService.online(id);
        return Result.ok();
    }
}