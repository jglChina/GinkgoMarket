package uestc.ginkgomarket;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

    /*
     * 项目启动类
     * @SpringBootApplication 是一个组合注解，包含三件事：
     *   1. @Configuration        —— 声明这是配置类
     *   2. @EnableAutoConfiguration —— 开启自动装配，Spring Boot 根据依赖自动配置好组件
     *   3. @ComponentScan        —— 扫描当前包及子包下所有 @Controller/@Service/@Component
     * 所以这个类必须放在最外层包 com.GinkgoMarket 下，才能扫描到所有子包
     */
    @SpringBootApplication
    public class GinkgoMarketApplication {

        public static void main(String[] args) {
            SpringApplication.run(GinkgoMarketApplication.class, args);
            System.out.println("==========================================");
            System.out.println("  成电银杏市场后端启动成功");
            System.out.println("  端口: http://localhost:8080");
            System.out.println("==========================================");
        }
    }

