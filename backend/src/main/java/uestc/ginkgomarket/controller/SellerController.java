package uestc.ginkgomarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.service.SellerService;
import uestc.ginkgomarket.vo.SellerVO;

/**
 * 卖家公开主页接口（游客可访问，已在拦截器白名单放行）
 */
@Tag(name = "14-卖家主页")
@RestController
@RequestMapping("/api/seller")
public class SellerController {

    @Autowired
    private SellerService sellerService;

    @Operation(summary = "卖家主页信息（信用分、在售数、平均评分、好评率）")
    @GetMapping("/{id}")
    public Result<SellerVO> profile(@PathVariable Long id) {
        return Result.ok(sellerService.getProfile(id));
    }
}
