package com.chm.book.cloud.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.lang.annotation.Annotation;

@Configuration
public class FilterConfig {

    @Bean
    @Order(-1)  // 数值越小，执行优先级越高（建议设置为负数，确保在默认过滤器前执行）
    public GlobalFilter customGlobalFilter() {
        return (exchange, chain) -> {
            // 过滤器逻辑（前置处理）
            System.out.println("自定义GlobalFilter执行 - 前置处理");

            // 继续执行后续过滤器链
            return chain.filter(exchange)
                    // 后置处理（响应返回时执行）
                    .then(Mono.fromRunnable(() -> {
                        System.out.println("自定义GlobalFilter执行 - 后置处理");
                    }));
        };
    }

    @Bean
    @Order(-10)  // 数值越小，优先级越高
    public WebFilter customWebFilter() {
        return new WebFilter() {
            @Override
            public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
                // 前置处理（如日志打印、参数修改等）
                System.out.println("WebFilter 前置处理：" + exchange.getRequest().getPath());

                // 继续执行后续过滤器链
                return chain.filter(exchange)
                        // 后置处理（响应返回时执行）
                        .then(Mono.fromRunnable(() -> {
                            System.out.println("WebFilter 后置处理：" + exchange.getResponse().getStatusCode());
                        }));
            }
        };
    }
}
