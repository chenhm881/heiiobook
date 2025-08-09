package com.chm.book.cloud.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

public class CustomGatewayFilter implements GatewayFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 自定义过滤器逻辑（示例：打印请求路径）
        System.out.println("【CustomGatewayFilter】请求路径：" + exchange.getRequest().getPath());
        return chain.filter(exchange);
    }
}
