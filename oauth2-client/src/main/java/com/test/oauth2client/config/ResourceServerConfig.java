package com.test.oauth2client.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.web.server.ServerWebExchange;

@Configuration
@EnableWebFluxSecurity  // 启用 WebFlux 安全（适配 Gateway）
public class GatewaySecurityConfig {

    // 配置路由安全规则（替代 Servlet 中的 HttpSecurity）
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                // 配置路由权限
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/public/**").permitAll()  // 公开路由
                        .pathMatchers("/api/**").authenticated()  // 需要认证的路由
                        .anyExchange().authenticated()  // 其他所有路由需要认证
                )
                // 替代 deprecated 的 formLogin()，使用 lambda 表达式配置
                .formLogin(formLogin -> formLogin
                        // 可选：自定义登录页面路径
                        .loginPage("/login")
                        // 可选：自定义登录成功后的跳转路径
                        .authenticationSuccessHandler(successHandler())
                )
                .logout(logout -> logout
                        // 可选：自定义注销路径
                        .logoutUrl("/logout")
                )
                .csrf(csrf -> csrf.disable()) // 禁用 CSRF（网关场景通常不需要）
                .build();
    }

    // 自定义登录成功处理器（正确获取响应的写法）
    private ServerAuthenticationSuccessHandler successHandler() {
        return (webFilterExchange, authentication) -> {
            // 通过 webFilterExchange.getExchange() 获取 ServerWebExchange
            ServerWebExchange exchange = webFilterExchange.getExchange();
            // 设置重定向（示例：登录成功后重定向到首页）
            exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.FOUND);
            exchange.getResponse().getHeaders().setLocation(
                    org.springframework.web.util.UriComponentsBuilder.fromPath("/").build().toUri()
            );
            return exchange.getResponse().setComplete();
        };
    }
}
