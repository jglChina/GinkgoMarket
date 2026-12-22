package uestc.ginkgomarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.dto.AvatarUpdateDTO;
import uestc.ginkgomarket.service.UserService;
import uestc.ginkgomarket.util.UserContext;

/**
 * 用户接口（需要登录，由 JwtInterceptor 拦截）
 */
@Tag(name = "02-用户")
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "获取当前登录用户的 id（验证拦截器）")
    @GetMapping("/me")
    public Result<Long> me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.ok(UserContext.getUserId());
    }

    @Operation(summary = "修改当前登录用户头像")
    @PostMapping("/avatar")
    public Result<Void> updateAvatar(@RequestBody @Valid AvatarUpdateDTO dto,
                                     @RequestHeader(value = "Authorization", required = false) String authorization) {
        userService.updateAvatar(dto.getAvatar());
        return Result.ok();
    }
}
