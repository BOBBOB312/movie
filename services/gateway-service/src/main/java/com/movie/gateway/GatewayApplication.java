package com.movie.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API网关服务入口类。
 * <p>
 * 作为微服务架构的统一入口，负责路由转发、跨域配置、负载均衡等功能。
 * 使用Spring Cloud Gateway实现。
 *
 * @author MovieHub Team
 * @version 1.0.0
 * @since 1.0.0
 */
@SpringBootApplication
public class GatewayApplication {

    /**
     * 应用入口方法。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
