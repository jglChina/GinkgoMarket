package uestc.ginkgomarket.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.common.ResultCode;
import uestc.ginkgomarket.util.JwtUtil;
import uestc.ginkgomarket.util.UserContext;

/**
 * JWT 登录校验拦截器
 * 实现 HandlerInterceptor 接口，在 Controller 执行前做检查
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    /** Spring Boot 自动提供的 Jackson 对象，用来把 Result 转成 JSON 写回响应 */
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 在每个 Controller 方法执行前调用
     * @return true 放行，false 拒绝（后续不会再执行 Controller）
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求直接放行
        //    浏览器带自定义请求头（Authorization）跨域时，会先发一个 OPTIONS 请求探路，
        //    这个请求是不带 token 的，如果不放行，前端跨域会直接失败
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头 Authorization 中取 token
        //    约定格式：Authorization: Bearer eyJhbGciOi...
        String authHeader = request.getHeader("Authorization");
        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);  // 去掉 "Bearer " 这 7 个字符
        }

        // 校验 token
        Long userId = token == null ? null : jwtUtil.getUserId(token);
        if (userId == null) {
            // 没带 token、格式不对、被篡改、已过期 → 统一返回 401
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);   // HTTP 状态码 401
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(
                    Result.fail(ResultCode.UNAUTHORIZED)
            ));
            return false;
        }

        // 校验通过：把 userId 存入 ThreadLocal，后续 Controller 能直接取
        UserContext.setUserId(userId);
        return true;
    }

    /**
     * Controller 执行完成、响应写完之后调用（无论成功还是抛异常都会执行）
     * 在这里清理 ThreadLocal，避免线程被复用时残留上一个用户的身份
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}