package uestc.ginkgomarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.service.FavoriteService;
import uestc.ginkgomarket.vo.FavoriteVO;

/**
 * 收藏接口
 * 全部在 /api/favorite/** 下，拦截器默认要求登录
 * 各个方法里的 authorization 参数只是为了让 Knife4j 显示请求头输入框（拦截器已经校验过了）
 */
@Tag(name = "06-收藏")
@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Operation(summary = "收藏商品")
    @PostMapping("/add/{productId}")
    public Result<Void> add(@PathVariable Long productId,
                            @RequestHeader(value = "Authorization", required = false) String authorization) {
        favoriteService.add(productId);
        return Result.ok();
    }

    @Operation(summary = "取消收藏")
    @DeleteMapping("/remove/{productId}")
    public Result<Void> remove(@PathVariable Long productId,
                               @RequestHeader(value = "Authorization", required = false) String authorization) {
        favoriteService.remove(productId);
        return Result.ok();
    }

    @Operation(summary = "查询是否已收藏（true/false）")
    @GetMapping("/check/{productId}")
    public Result<Boolean> check(@PathVariable Long productId,
                                 @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(favoriteService.isFavorite(productId));
    }

    @Operation(summary = "我的收藏列表（分页）")
    @GetMapping("/list")
    public Result<PageResult<FavoriteVO>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "12") Integer pageSize,
                                               @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(favoriteService.myList(pageNum, pageSize));
    }
}