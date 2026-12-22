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
import uestc.ginkgomarket.dto.AdminUserQueryDTO;
import uestc.ginkgomarket.service.UserService;
import uestc.ginkgomarket.vo.AdminUserVO;

/**
 * 管理端-用户管理（需要登录且 role = ADMIN）
 */
@Tag(name = "11-管理端-用户")
@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "用户列表（关键词匹配账号/昵称，可按状态筛选）")
    @GetMapping("/list")
    public Result<PageResult<AdminUserVO>> list(AdminUserQueryDTO dto,
                                                @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(userService.adminList(dto));
    }

    @Operation(summary = "启用/禁用用户（status：1-正常 0-禁用）")
    @PostMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @RequestParam Integer status,
                                     @RequestHeader(value = "Authorization", required = false) String authorization) {
        userService.updateStatus(id, status);
        return Result.ok();
    }
}
