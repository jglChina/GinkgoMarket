package uestc.ginkgomarket.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import uestc.ginkgomarket.common.Result;
import uestc.ginkgomarket.common.ResultCode;
import uestc.ginkgomarket.entity.User;
import uestc.ginkgomarket.mapper.UserMapper;
import uestc.ginkgomarket.util.UserContext;

/**
 * 管理员权限拦截器
 * 只拦截 /api/admin/**，执行顺序在 JwtInterceptor 之后
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // JwtInterceptor 已经把 userId 放进 UserContext
        Long userId = UserContext.getUserId();

        // 查数据库确认角色（不直接信任 token 里的 role，保证权限变更立即生效）
        User user = userId == null ? null : userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);   // HTTP 403
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(Result.fail(ResultCode.FORBIDDEN)));
            return false;
        }
        return true;
    }
}
