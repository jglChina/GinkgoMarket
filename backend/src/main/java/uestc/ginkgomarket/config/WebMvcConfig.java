package uestc.ginkgomarket.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import uestc.ginkgomarket.interceptor.AdminInterceptor;
import uestc.ginkgomarket.interceptor.JwtInterceptor;

/**
 * Web MVC 配置：拦截器 + 静态资源映射
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Autowired
    private AdminInterceptor adminInterceptor;

    /** 读取上传目录 */
    @Value("${file.upload-path}")
    private String uploadPath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/ping",
                        "/api/category/list",
                        "/api/product/list",     // 商品列表：游客也能浏览
                        "/api/product/detail/**",     // 商品详情：游客可看
                        "/api/review/product/**",    // 商品评价列表：游客可看
                        "/api/review/user/**",       // 卖家收到的评价：游客可看
                        "/api/seller/**"             // 卖家公开主页：游客可看
                );

        // 管理端接口：先过 JwtInterceptor（登录校验），再过 AdminInterceptor（角色校验）
        // 注册顺序 = 执行顺序，所以必须写在 jwtInterceptor 之后
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/api/admin/**");
    }

    /**
     * 静态资源映射：把 URL 路径 /upload/** 映射到磁盘目录 uploadPath
     * 这样 /upload/abc.png 就会去 D:/.../upload/abc.png 找文件
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath);
    }
}