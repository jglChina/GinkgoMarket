package uestc.ginkgomarket.controller;
import uestc.ginkgomarket.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查接口
 * 作用：验证"浏览器 → Spring MVC → 返回 JSON"这条链路是通的
 * 阶段验收后可以删除
 *
 * @RestController = @Controller + @ResponseBody，返回值自动转成 JSON
 * @RequestMapping 定义这个类下所有接口的公共前缀
 */

@Tag(name = "00-健康检查")
@RestController
@RequestMapping("/api")
public class HealthController {

    /**
     * @GetMapping 表示只接受 GET 请求，完整路径 = 类上的 /api + 方法上的 /ping
     * @Operation 是 Knife4j 的注解，给接口文档写说明
     */
    @Operation(summary = "连通性测试，返回 pong 即表示后端正常")
    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("pong");
    }
}