package uestc.ginkgomarket.util;

import cn.hutool.core.convert.Convert;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.JWTValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类：负责签发 token 和校验 token
 * @Component 把它交给 Spring 管理，Service 里可以 @Autowired 注入
 */
@Component
public class JwtUtil {

    /** @Value 读取 application.yml 里的 jwt.secret */
    @Value("${jwt.secret}")
    private String secret;

    /** 读取 jwt.expire（毫秒） */
    @Value("${jwt.expire}")
    private long expire;

    /**
     * 签发 token
     * @param userId 用户 id，放进 payload
     * @param role   角色，后面做权限校验时能直接从 token 取，不用再查数据库
     */
    public String createToken(Long userId, String role) {
        Date now = new Date();
        return JWT.create()
                // 自定义载荷：往 payload 里塞两个字段
                .setPayload("userId", userId)
                .setPayload("role", role)
                .setIssuedAt(now)                                    // iat 签发时间（标准字段）
                .setExpiresAt(new Date(now.getTime() + expire))     // exp 过期时间（标准字段）
                .setKey(secret.getBytes(StandardCharsets.UTF_8))    // 用密钥签名
                .sign();
    }

    /**
     * 从 token 解析 userId
     * 校验失败（签名不对 / 已过期 / 格式错）统一返回 null
     */
    public Long getUserId(String token) {
        try {
            byte[] key = secret.getBytes(StandardCharsets.UTF_8);
            // 验签名：payload 被改过一个字符这一句就返回 false
            if (!JWTUtil.verify(token, key)) {
                return null;
            }
            // 验过期时间
            JWT jwt = JWTUtil.parseToken(token);
            JWTValidator.of(jwt).validateDate();
            // 取 payload 里的 userId，转成 Long 返回
            return Convert.toLong(jwt.getPayload("userId"));
        } catch (Exception e) {
            // 过期会抛 ValidateException，格式错误会抛别的异常，统一当无效处理
            return null;
        }
    }
}