package com.chm.book.cloud.filter;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Configuration
public class CustomCircuitBreakerFilter {

    // 全局过滤器中使用熔断注解
    @Bean
    public GlobalFilter circuitBreakerGlobalFilter() {
        return (exchange, chain) -> {
            // 调用带熔断注解的方法
            return processWithCircuitBreaker(exchange, chain);
        };
    }

    // 用 @CircuitBreaker 注解标记需要熔断的逻辑
    @CircuitBreaker(name = "customFilterCircuit", fallbackMethod = "filterFallback")
    private Mono<Void> processWithCircuitBreaker(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 这里可以是复杂的业务逻辑（如调用外部服务获取数据）
        return chain.filter(exchange);
    }

    // 熔断降级方法（参数和返回值需与被注解方法一致）
    private Mono<Void> filterFallback(ServerWebExchange exchange, GatewayFilterChain chain, Exception e) {
        // 降级逻辑：返回默认响应或提示
        exchange.getResponse().setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
        return exchange.getResponse().setComplete();
    }
}