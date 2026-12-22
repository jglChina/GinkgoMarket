package uestc.ginkgomarket.controller;

import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.dto.LoginDTO;
import uestc.ginkgomarket.dto.RegisterDTO;
import uestc.ginkgomarket.vo.LoginVO;
import uestc.ginkgomarket.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：注册 / 登录
 */
@Tag(name = "01-认证")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Valid RegisterDTO dto) {
        userService.register(dto);
        return Result.ok();
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        // 和注册的区别：登录有返回值，所以用 Result.ok(数据) 而不是 Result.ok()
        return Result.ok(userService.login(dto));
    }
}